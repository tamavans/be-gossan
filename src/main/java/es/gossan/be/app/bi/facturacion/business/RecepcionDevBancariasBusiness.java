package es.gossan.be.app.bi.facturacion.business;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import es.gossan.be.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasAsignacionesSPBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.core.WrapperDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;

@Component("recepcionDevBancariasBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RecepcionDevBancariasBusiness implements IRecepcionDevBancariasBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -2596141404672290506L;

    private static final Logger logger = Logger.getLogger(RecepcionDevBancariasBusiness.class);

    @Autowired
    private ICargosBIBusiness cargosBIBusiness;
    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;
    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    @Autowired
    private ICollectionCOBusiness collectionCOBusiness;
    @Autowired
    private IIncidenciasAsignacionesSPBusiness incidenciasAsignacionesSPBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    private enum TIPO_FICHERO {
        N19("51"), SEPA_RECHAZOS("12"), SEPA_DEVOLUCIONES("22"), SEPA_DEVOLUCIONES_XML("CstmrPmtStsRpt");

        private String code;

        private TIPO_FICHERO(String code) {
            this.code = code;
        }

        // public String getCode() {
        // return code;
        // }
        public static TIPO_FICHERO inverser(String codigo) {
            if (!StringUtils.isBlank(codigo)) {
                for (TIPO_FICHERO tf : TIPO_FICHERO.values()) {
                    if (StringUtils.equalsIgnoreCase(tf.code, codigo)) {
                        return tf;
                    }
                }
            }
            return null;
        }
    }

    public void init() {
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ErroresRecepcionCSBDTO> leerFichero(GenCSBSEPADTO dto) throws RuleException, BusinessException {
        String sLinea = "";
        Date fecha = null; // fecha de la oepración, la guardaremos en cointro cartera y lo leemos de las lineas del acreeedor
        BufferedReader in = null;
        List<ErroresRecepcionCSBDTO> lista = null;

        lista = new ArrayList<ErroresRecepcionCSBDTO>();

        try {
            BufferedInputStream bis = new BufferedInputStream(new ByteArrayInputStream(dto.getIs()));
            boolean leerfechafichero = false;
            // dto.getFechaDevolucion() != null;

            TIPO_FICHERO tipo = null;

            if (dto.getFechaDevolucion() != null) {
                fecha = dto.getFechaDevolucion();
            } else {
                leerfechafichero = true;
            }

            if (StringUtils.endsWith(StringUtils.upperCase(dto.getFileName()), "XML") || esXML(bis)) {
                // in = new BufferedReader(new InputStreamReader(bis, Charset.forName("UTF-8")));
                tipo = tratarSEPAXML(dto, lista, bis, leerfechafichero ? null : dto.getFechaDevolucion());
            } else {
                in = new BufferedReader(new InputStreamReader(bis, Charset.forName("ASCII")));
                while ((sLinea = in.readLine()) != null) {
                    // AHORA PROCESAMOS
                    if (!StringUtils.isBlank(sLinea)) {
                        // Modificamos para pasar de la cabecera del presentador e irnos directamente a la cabecera del presentador.
                        if (tipo == null) {
                            tipo = TIPO_FICHERO.inverser(StringUtils.substring(sLinea, 0, 2));
                        }

                        if (tipo != null) { // Hasta que se encuentre la cabecera del acreedor...
                            logger.debug("leerFicheroCSB: " + StringUtils.substring(sLinea, 0, 4));// N19 tiene 4char
                            switch (tipo) {
                                case N19:
                                    if (leerfechafichero) {
                                        fecha = leerLineaAcreedorN19(sLinea, fecha);
                                    }
                                    // el valor de la fecha será el informado o bien el actual si no tiene configurado el parametro FECHA_N19_FICHERO
                                    // o el
                                    // del
                                    // fichero si tiene informado el paramtro en gs_apram
                                    leerLineaDeudorN19(dto, sLinea, lista, fecha);
                                    break;
                                case SEPA_DEVOLUCIONES:
                                    if (leerfechafichero) {
                                        fecha = leerLineaAcreedorSEPADev(sLinea, fecha);
                                    }
                                    leerLineaDeudorSEPADev(dto, sLinea, lista, fecha);
                                    break;
                                case SEPA_RECHAZOS:
                                    if (leerfechafichero) {
                                        fecha = leerLineaAcreedorSEPARechazos(sLinea, fecha);
                                    }
                                    leerLineaDeudorSEPARechazos(dto, sLinea, lista, fecha);
                                    break;
                                default:
                                    throw new RuleException(
                                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_TIPO_FICH));
                            }
                        }
                    }
                }
            }
            if (tipo == null) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_TIPO_FICH));
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (Exception ioe) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ioe);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        return lista;
    }

    private boolean esXML(BufferedInputStream is) {
        try {
            is.mark(100);

            byte[] buffer = new byte[100];
            is.read(buffer);
            String linea = new String(buffer, Charset.forName("UTF-8"));
            if (StringUtils.startsWith(linea, "<?xml")) {
                is.reset();
                return true;
            }
            is.reset();

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return false;
    }

    private TIPO_FICHERO tratarSEPAXML(GenCSBSEPADTO dto, List<ErroresRecepcionCSBDTO> errores, InputStream file, Date fechaUsuario)
            throws Exception {
        // StringBuilder xml = new StringBuilder();
        // String line = "";
        // while ((line = file.readLine()) != null) {
        // xml.append(line);
        // }
        // line = null;

        List<WrapperDTO<String, String>> tokensNFactura = new ArrayList<>();
        FormaPagoCODTO filtro = new FormaPagoCODTO();
        filtro.setFiltroN19(Boolean.TRUE);
        List<FormaPagoCODTO> listFPago = formaPagoCOBusiness.find(filtro);

        if (listFPago != null && !listFPago.isEmpty()) {
            String[] aux;
            for (FormaPagoCODTO e : listFPago) {
                if (!StringUtils.isBlank(e.getTxtDescripcionDefecto())) {
                    aux = e.getTxtDescripcionDefecto().split("%NUMFACTURA%");
                    if (aux.length > 1) {
                        tokensNFactura.add(new WrapperDTO<String, String>(aux[0], StringUtils.substringBetween(aux[1], "", "%")));
                    }
                }
            }
        }
        listFPago = null;

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(file);
        // Document doc = db.parse( new ByteArrayInputStream(xml.toString().getBytes(StandardCharsets.UTF_8)));
        doc.normalize();
        XPath xPath = XPathFactory.newInstance().newXPath();

        NodeList nodeList = (NodeList) xPath.compile("//Document/CstmrPmtStsRpt/OrgnlPmtInfAndSts/TxInfAndSts").evaluate(doc, XPathConstants.NODESET);
        if (nodeList != null && nodeList.getLength() > 0) {

            Node node = null;
            String nombre = "";
            String refInterna = "";
            String concepto = "";
            String motivo = ""; // motivo de la devolucion -- 1

            ErroresRecepcionCSBDTO error = null;
            Date fDev = fechaUsuario;

            if (fechaUsuario == null) {
                fDev = new SimpleDateFormat("yyyy-MM-dd").parse(xPath.compile("//Document/CstmrPmtStsRpt/GrpHdr/CreDtTm").evaluate(doc));
            }
            for (int i = 0; i < nodeList.getLength(); i++) {
                node = nodeList.item(i);
                motivo = xPath.compile("./StsRsnInf/Rsn/Cd").evaluate(node);
                // refInterna = xPath.compile("./OrgnlTxRef/RmtInf/Strd/CdtrRefInf/Ref").evaluate(node);
                refInterna = xPath.compile("./OrgnlEndToEndId").evaluate(node);
                concepto = xPath.compile("./OrgnlTxRef/RmtInf/Ustrd").evaluate(node);
                nombre = xPath.compile("./OrgnlTxRef/Dbtr/Nm").evaluate(node);
                //
                String valor = "";
                try {
                    valor = StringUtils.trim(StringUtils.substringBetween(concepto, "FACT. NUM:", "FECHA"));
                } catch (Exception ex) {
                    logger.error(ex.getMessage() + ": " + String.valueOf(concepto), ex);
                }

                if (StringUtils.isBlank(valor)) {
                    if (!tokensNFactura.isEmpty()) {
                        for (WrapperDTO<String, String> e : tokensNFactura) {
                            try {
                                valor = StringUtils.trim(StringUtils.substringBetween(concepto, e.getDto(), e.getValue()));
                                if (!StringUtils.isBlank(valor)) {
                                    break;
                                }
                            } catch (Exception ex) {
                                logger.error(ex.getMessage() + ": " + String.valueOf(concepto), ex);
                            }
                        }
                    }

                    if (StringUtils.isBlank(valor)) {
                        try {
                            valor = StringUtils.trim(StringUtils.substringBetween(concepto, "FACT:", "-"));
                        } catch (Exception ex) {
                            logger.error(ex.getMessage() + ": " + String.valueOf(concepto), ex);
                            valor = null;
                        }
                    }

                }

                if (!StringUtils.isBlank(valor)) {
                    concepto = valor;
                }
                // if (fechaUsuario == null) {
                // fDev = new SimpleDateFormat("yyyy-MM-dd").parse(xPath.compile("./OrgnlTxRef/ReqdColltnDt").evaluate(node));
                // }

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIX_OBSERVACIONES_SEPA);
                if (param == null || StringUtils.isBlank(param.getValor())) {
                    error = realizarAccion(TIPO_FICHERO.SEPA_DEVOLUCIONES, nombre, refInterna, concepto, motivo, dto.getFileName(), fDev);
                } else {
                    fixObservaciones(refInterna, concepto, dto.getFileName());
                }
                if (error != null) {
                    errores.add(error);
                }
            }

        } else {
            return null;
        }
        return TIPO_FICHERO.SEPA_DEVOLUCIONES_XML;
    }

    /**
     * Fecha es un parametro de entrada salida
     */
    private Date leerLineaAcreedorN19(String sLinea, Date fecha) throws RuleException, BusinessException {
        // fecha es un parametro de entrada y salida.
        if (StringUtils.substring(sLinea, 0, 4).compareTo("5190") == 0 || StringUtils.substring(sLinea, 0, 4).compareTo("5195") == 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("ddMMyy");
            String sFecha = StringUtils.substring(sLinea, 16, 22);
            logger.debug("sFecha: " + sFecha);
            try {
                fecha = sdf.parse(sFecha);
            } catch (ParseException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        return fecha;
    }

    /**
     * lee lineas del fichero de tipo N19
     * 
     * @throws ApiException
     */
    private void leerLineaDeudorN19(GenCSBSEPADTO dto, String sLinea, List<ErroresRecepcionCSBDTO> lista, Date fecha)
            throws RuleException, BusinessException, ApiException {

        ErroresRecepcionCSBDTO error = null;

        if (StringUtils.substring(sLinea, 0, 4).compareTo("5690") == 0 || StringUtils.substring(sLinea, 0, 4).compareTo("5695") == 0) {
            if (logger.isDebugEnabled()) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyy");
                logger.debug("sFecha cobro: " + sdf.format(fecha));
            }
            String nombre = StringUtils.substring(sLinea, 28, 68); // Nombre o razon social -- 40
            String refInterna = StringUtils.substring(sLinea, 104, 114); // Codigo de referencia interna -- 10
            String concepto = StringUtils.substring(sLinea, 114, 154); // Concepto -- 40
            String motivo = StringUtils.substring(sLinea, 154, 155); // motivo de la devolucion -- 1
            try {
                concepto = concepto.substring(13, concepto.indexOf("FECHA") - 1);// numFactura
            } catch (Exception ex) {
                concepto = null;
            }
            error = realizarAccion(TIPO_FICHERO.N19, nombre, refInterna, concepto, motivo, dto.getFileName(), fecha);
            if (error != null) {
                lista.add(error);
            }
        }
    }

    private Date leerLineaAcreedorSEPARechazos(final String sLinea, Date fecha) throws BusinessException {
        String idLinea = StringUtils.substring(sLinea, 0, 2);

        if (StringUtils.equalsIgnoreCase(idLinea, "12")) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String sFecha = StringUtils.substring(sLinea, 45, 53);
            logger.debug("sFecha: " + sFecha);
            try {
                if (!StringUtils.isBlank(sFecha)) {
                    fecha = sdf.parse(sFecha);
                }
            } catch (ParseException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        return fecha;
    }

    /**
     * lee deudor lineas del fichero de tipo N19
     * 
     * @throws ApiException
     */
    private void leerLineaDeudorSEPARechazos(GenCSBSEPADTO dto, final String sLinea, List<ErroresRecepcionCSBDTO> lista, Date fecha)
            throws RuleException, BusinessException, ApiException {
        ErroresRecepcionCSBDTO error = null;

        String idLinea = StringUtils.substring(sLinea, 0, 2);

        if (StringUtils.equalsIgnoreCase(idLinea, "13")) {
            if (logger.isDebugEnabled()) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyy");
                logger.debug("sFecha cobro: " + sdf.format(fecha));
            }
            String nombre = StringUtils.trim(StringUtils.substring(sLinea, 118, 188)); // Nombre o razon social -- 40
            String refInterna = StringUtils.trim(StringUtils.substring(sLinea, 10, 45)); // Codigo de referencia interna -- 10
            String concepto = StringUtils.trim(StringUtils.substring(sLinea, 441, 581)); // Concepto -- 40
            String motivo = StringUtils.trim(StringUtils.substring(sLinea, 581, 585)); // motivo de la devolucion -- 1
            try {
                concepto = concepto.substring(13, concepto.indexOf("FECHA") - 1);// numFactura
            } catch (Exception ex) {
                concepto = null;
            }
            error = realizarAccion(TIPO_FICHERO.SEPA_RECHAZOS, nombre, refInterna, concepto, motivo, dto.getFileName(), fecha);
            if (error != null) {
                lista.add(error);
            }
        }
    }

    private Date leerLineaAcreedorSEPADev(final String sLinea, Date fecha) throws BusinessException {
        String idLinea = StringUtils.substring(sLinea, 0, 2);

        if (StringUtils.equalsIgnoreCase(idLinea, "22")) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String sFecha = StringUtils.substring(sLinea, 45, 53);
            logger.debug("sFecha: " + sFecha);
            try {
                if (!StringUtils.isBlank(sFecha)) {
                    fecha = sdf.parse(sFecha);
                }
            } catch (ParseException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }

        return fecha;
    }

    /**
     * lee deudor lineas del fichero de tipo N19
     * 
     * @throws ApiException
     */
    private void leerLineaDeudorSEPADev(GenCSBSEPADTO dto, final String sLinea, List<ErroresRecepcionCSBDTO> lista, Date fecha)
            throws RuleException, BusinessException, ApiException {
        ErroresRecepcionCSBDTO error = null;

        String idLinea = StringUtils.substring(sLinea, 0, 2);

        if (StringUtils.equalsIgnoreCase(idLinea, "23")) {
            if (logger.isDebugEnabled()) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyy");
                logger.debug("sFecha cobro: " + sdf.format(fecha));
            }
            String nombre = StringUtils.trim(StringUtils.substring(sLinea, 118, 188)); // Nombre o razon social -- 40
            String refInterna = StringUtils.trim(StringUtils.substring(sLinea, 10, 45)); // Codigo de referencia interna -- 10
            String concepto = StringUtils.trim(StringUtils.substring(sLinea, 441, 581)); // Concepto -- 40
            String motivo = StringUtils.trim(StringUtils.substring(sLinea, 581, 585)); // motivo de la devolucion -- 1
            try {
                concepto = concepto.substring(13, concepto.indexOf("FECHA") - 1);// numFactura
            } catch (Exception ex) {
                concepto = null;
            }
            error = realizarAccion(TIPO_FICHERO.SEPA_DEVOLUCIONES, nombre, refInterna, concepto, motivo, dto.getFileName(), fecha);
            if (error != null) {
                lista.add(error);
            }
        }
    }

    private void fixObservaciones(String refInterna, String numFactura, String fileName) {
        try {
            List<IntroCarteraCODTO> elist = null;
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            try {
                intro.setCodIntroCartera(Long.parseLong(refInterna.trim()));
                elist = introCarteraCOBusiness.find(intro);
            } catch (NumberFormatException ex) {
                elist = null;
            }

            // 1 Obtener el registro co intro cartera
            intro = null;
            if (elist != null && !elist.isEmpty()) {
                intro = elist.get(0);
            } else {
                if (!StringUtils.isBlank(numFactura)) {
                    intro = new IntroCarteraCODTO();
                    intro.setCodIntroCartera(null);
                    intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PAGO_BANCARIO.getId());
                    intro.setMaxFecIntro(Boolean.TRUE);
                    intro.setFactura(new FacturaBIDTO());
                    // FACTURA NUM: 001062 FECHA: 01/02/20 14
                    intro.getFactura().setNumFactura(StringUtils.trim(numFactura));
                    elist = introCarteraCOBusiness.find(intro);
                    intro = null;
                    if (elist != null && !elist.isEmpty()) {
                        intro = elist.get(0);
                        refInterna = String.valueOf(intro.getCodIntroCartera());
                        // TODO: pendiente de revision.
                    }
                }
            }

            if (intro != null) {
                intro.setTxtObsDesaplicado(fileName);
                introCarteraCOBusiness.fixTxtObsDesaplicado(intro);
            }

        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    private ErroresRecepcionCSBDTO realizarAccion(TIPO_FICHERO tipoFichero, String nombre, String refInterna, String numFactura, String motivo,
            String sFile, Date fecha) throws RuleException, BusinessException, ApiException {

        ErroresRecepcionCSBDTO error = null;
        boolean gestionDeuda = false;
        boolean debug = false;
        ParamGSDTO param = null;

        if (fecha == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_FECHA_NULA));
        }

        // negocio
        try {
            List<IntroCarteraCODTO> elist = null;
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            try {
                intro.setCodIntroCartera(Long.parseLong(refInterna.trim()));
                elist = introCarteraCOBusiness.find(intro);
            } catch (NumberFormatException ex) {
                elist = null;
            }

            // 1 Obtener el registro co intro cartera
            intro = null;
            if (elist != null && !elist.isEmpty()) {
                intro = elist.get(0);
            } else {
                if (!StringUtils.isBlank(numFactura)) {
                    intro = new IntroCarteraCODTO();
                    intro.setCodIntroCartera(null);
                    intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.PAGO_BANCARIO.getId());
                    intro.setMaxFecIntro(Boolean.TRUE);
                    intro.setFactura(new FacturaBIDTO());
                    // FACTURA NUM: 001062 FECHA: 01/02/20 14
                    intro.getFactura().setNumFactura(StringUtils.trim(numFactura));
                    elist = introCarteraCOBusiness.find(intro);
                    intro = null;
                    if (elist != null && !elist.isEmpty()) {
                        intro = elist.get(0);
                        refInterna = String.valueOf(intro.getCodIntroCartera());
                    }
                }
            }

            if (intro != null) {
                if (intro.getIndDesaplicado() == null || intro.getIndDesaplicado() <= 0) {
                    // Desaplicar pago devolución.
                    IntroCarteraCODTO filtro = new IntroCarteraCODTO();
                    filtro.setCodIntroCartera(Long.parseLong(refInterna.trim()));
                    if (!StringUtils.isBlank(motivo)) {
                        switch (tipoFichero) {
                            case N19:
                                Integer imotivo = Integer.parseInt(motivo);
                                filtro.setIndDesaplicado(imotivo + 10l); // Se saca del pl
                                break;
                            default:
                                filtro.setIndDesaplicado(obtenerCodigoDesaplicado(tipoFichero, motivo));
                                // TODO Pendiente de indicar el motivo
                        }
                    } else {
                        filtro.setIndDesaplicado(CodigosDesaplicado.MOTIVO_NO_ESPECIFICADO.getCodigo());
                    }
                    filtro.setTxtObservaciones(sFile);
                    filtro.setFecDesaplicacion(fecha);

                    Double recargoDirecto = null;
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CARGO_DIRECTO_DEVOLUCION);
                    if (param != null && !StringUtils.isEmpty(param.getValor())) {
                        try {
                            recargoDirecto = Double.parseDouble(param.getValor());
                        } catch (Exception ex) {
                            recargoDirecto = null;
                        }
                    }
                    // Desaplicar el pago
                    int result = collectionCOBusiness.desaplicarPagoDevolucion(filtro, recargoDirecto);
                    recargoDirecto = null;

                    if (result == -10) {// temporal por no usar la agrupación de pagos.
                        error = new ErroresRecepcionCSBDTO();
                        error.setNombre(nombre);
                        error.setCodigo(refInterna);
                        error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_AGRUPACION_PAGOS));
                    } else {
                        if (result < 0) {
                            error = new ErroresRecepcionCSBDTO();
                            error.setNombre(nombre);
                            error.setCodigo(refInterna);
                            error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FACTURA_NO_DESAPLICAR));
                        } else {
                            if (result != 0) {

                                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
                                gestionDeuda = (param != null && !StringUtils.isBlank(param.getValor()));
                                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO_DEBUG);
                                debug = (param != null && !StringUtils.isBlank(param.getValor()));
                                param = null;

                                // 2 Gestionar la deuda
                                if ((gestionDeuda || debug) && intro != null && intro.getCodCliente() != null) {
                                    // GEstion incidencias - Alta
                                    IncidenciasPasosSPDTO paso = new IncidenciasPasosSPDTO();
                                    IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
                                    incidencia.setCliente(new ClienteCCDTO(intro.getCodCliente()));
                                    incidencia.setAbonado(new AbonadosCCDTO(-1l));
                                    incidencia.setFactura(intro.getFactura());

                                    paso.setIncidencia(incidencia);

                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_DEFECTO);
                                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                                        paso.setTxtDescripcion(param.getValor());
                                    }

                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
                                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                                        try {
                                            paso.setEstado(new EstadosSPDTO(Long.parseLong(param.getValor())));
                                        } catch (Exception ex) {
                                            paso.setEstado(new EstadosSPDTO());
                                            logger.warn(ex.getMessage(), ex);
                                        }
                                    }

                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ASIGNA);
                                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                                        try {
                                            paso.setCodAsignacion(Long.parseLong(param.getValor()));
                                        } catch (Exception ex) {
                                            paso.setCodAsignacion(null);
                                            logger.warn(ex.getMessage(), ex);
                                        }
                                    }

                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO);
                                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                                        try {
                                            paso.setTrabajo(new TrabajosSPDTO(Long.parseLong(param.getValor()), null, null, null));
                                        } catch (Exception ex) {
                                            paso.setTrabajo(new TrabajosSPDTO());
                                            logger.warn(ex.getMessage(), ex);
                                        }
                                    }

                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_PRIORID);
                                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                                        try {
                                            paso.setPrioridad(new PrioridadesSPDTO(Long.parseLong(param.getValor()), null, null));
                                        } catch (Exception ex) {
                                            paso.setPrioridad(new PrioridadesSPDTO());
                                            logger.warn(ex.getMessage(), ex);
                                        }
                                    }

                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TIPO);
                                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                                        try {
                                            paso.setTipo(new TiposSPDTO(Long.parseLong(param.getValor()), null, null));
                                        } catch (Exception ex) {
                                            paso.setTipo(new TiposSPDTO());
                                            logger.warn(ex.getMessage(), ex);
                                        }
                                    }
                                    param = null;

                                    incidenciasPasosSPBusiness.create(paso);
                                    intro.setCodIncidencia(paso.getIncidencia().getId());
                                    introCarteraCOBusiness.updateIncidencia(intro);
                                    if (paso.getCodAsignacion() != null) {
                                        IncidenciasAsignacionesSPDTO iasig = new IncidenciasAsignacionesSPDTO();
                                        iasig.setAsignacion(new AsignacionesSPDTO(paso.getCodAsignacion())); // Leido del param GESTIONDEUDA_ASIGNA
                                        iasig.setIncidenciaPaso(paso);
                                        incidenciasAsignacionesSPBusiness.create(iasig);
                                    }

                                }

                                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPPORTE_CARGO_GESTION_DEV_N19);

                                // Gestionar iNSERTAR cArgos penalizaciones
                                if (param != null && !StringUtils.isBlank(param.getValor())) {
                                    String importe = param.getValor();
                                    PeriodosBIDTO periodo = null;

                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTION_DEV_PERIODO_FACTURA);
                                    if (param != null && !StringUtils.isBlank(param.getValor()) && intro.getFactura() != null
                                            && intro.getFactura().getId() != null) {
                                        FacturaBIDTO f = facturaBIBusiness.findHeader(intro.getFactura());
                                        if (f != null && f.getCodPeriodo() != null) {
                                            periodo = new PeriodosBIDTO(f.getCodPeriodo());
                                        }
                                    }
                                    if (periodo == null) {
                                        periodo = new PeriodosBIDTO();
                                        periodo.setCodCliente(intro.getCodCliente());
                                        periodo = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(periodo);
                                    }

                                    if (periodo == null) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                                                "El periodo no puede ser nulo ! para aplciar un cargo extra en la devolucion. CodCliente: "
                                                        + String.valueOf(intro.getCodCliente()));
                                    }

                                    CargosBIDTO cargos = new CargosBIDTO();
                                    cargos.setPeriodo(periodo);
                                    cargos.setCodCliente(intro.getCodCliente());
                                    cargos.setNumCargo(1l);
                                    cargos.setCodAbonado(-1l);
                                    cargos.setImpCargo(Double.parseDouble(StringUtils.replace(importe, ",", ".")));
                                    cargos.setIndDebe(1);
                                    cargos.setCodModulo(1l);
                                    cargos.setFecCargos(new Date());
                                    cargos.setConcepto(new ConceptosBIDTO());
                                    cargos.setNumUnidades(1d);
                                    cargos.setNumFactinterno(0l); // Si facturado numero interno de la factura, sino pues un 0
                                    cargos.setIndFacturable(1);
                                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COD_CONCEPTO_DEV_N19);
                                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                                        try {
                                            cargos.getConcepto().setId(Long.parseLong(param.getValor()));
                                        } catch (Exception e) {
                                            logger.warn(e.getMessage(), e);
                                            cargos.getConcepto().setId(null);
                                        }
                                    }
                                    param = null;
                                    cargosBIBusiness.create(cargos);
                                }
                            } else {
                                // Cliente no encontrado
                                // error = new ErroresRecepcionCSBDTO();
                                // error.setNombre(nombre);
                                // error.setCodigo(refInterna);
                                // error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_GET_N19_CSB_NADA_DESAPLICAR));
                                logger.info(">>>> PAGO DESPALICADO : [" + refInterna + "] ######");
                            }
                        }
                    }
                } else {
                    // Cliente desaplicado
                    // error = new ErroresRecepcionCSBDTO();
                    // error.setNombre(nombre);
                    // error.setCodigo(refInterna);
                    // error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_GET_N19_CSB_NADA_DESAPLICAR));
                    logger.info(">>>> PAGO DESPALICADO : [" + refInterna + "] ######");
                }
            } else {
                // Cliente no encontrado
                error = new ErroresRecepcionCSBDTO();
                error.setNombre(nombre);
                error.setCodigo(refInterna);
                error.setDetalleError(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_GET_N19_CSB_NO_ENCONTRADO));
            }
        } catch (NumberFormatException nfe) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), nfe);
        }

        return error;
    }

    private long obtenerCodigoDesaplicado(TIPO_FICHERO tipoFichero, String motivo) {
        switch (tipoFichero) {
            case SEPA_RECHAZOS:
                if (StringUtils.equalsIgnoreCase("AC01", motivo)) {
                    return CodigosDesaplicado.IBAN_INCORRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AC04", motivo)) {
                    return CodigosDesaplicado.NO_DOMICILIADO_OCC.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AC06", motivo)) {
                    return CodigosDesaplicado.CUENTA_BLQ.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AG01", motivo)) {
                    // AG01 20
                    return CodigosDesaplicado.NO_ADMITE_ADEUDO_DIRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AG02", motivo)) {
                    // AG02 28
                    return CodigosDesaplicado.COD_OPERACION_INCORRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AM05", motivo)) {
                    // AM05 17
                    return CodigosDesaplicado.ADEUDO_DUPLICADO_FDATOS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("BE01", motivo)) {
                    // BE01 29
                    return CodigosDesaplicado.TITULAR_NO_DEUDOR.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("FF01", motivo)) {
                    // FF01 31
                    return CodigosDesaplicado.FORMATO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MD01", motivo)) {
                    // MD01 30
                    return CodigosDesaplicado.MANDATO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MD02", motivo)) {
                    // MD02 30
                    return CodigosDesaplicado.MANDATO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MD07", motivo)) {
                    // MD07 21
                    return CodigosDesaplicado.DEUDOR_FALLECIDO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MS02", motivo)) {
                    // MS02 22
                    return CodigosDesaplicado.CLIENTE_RAZON_NO_ESP.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MS03", motivo)) {
                    // MS03 23
                    return CodigosDesaplicado.ENTIDAD_RAZON_NO_ESP.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RC01", motivo)) {
                    // RC01 24
                    return CodigosDesaplicado.BIC_INCORRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR01", motivo)) {
                    // RR01 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR02", motivo)) {
                    // RR02 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR03", motivo)) {
                    // RR03 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR04", motivo)) {
                    // RR04 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("SL01", motivo)) {
                    // SL01 25
                    return CodigosDesaplicado.SERVICIOS_ESPECIFICOS.getCodigo();
                }

                break;

            case SEPA_DEVOLUCIONES:
                if (StringUtils.equalsIgnoreCase("AC01", motivo)) {
                    // AC01 Número de cuenta incorrecto (IBAN no válido) 9 19
                    return CodigosDesaplicado.IBAN_INCORRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AC04", motivo)) {
                    // AC04 Cuenta cancelada 2 12
                    return CodigosDesaplicado.NO_DOMICILIADO_OCC.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AC06", motivo)) {
                    // AC06 Cuenta bloqueada y/o cuenta bloqueada por el deudor para Adeudos Directos 4 14
                    return CodigosDesaplicado.CUENTA_BLQ.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AG01", motivo)) {
                    // AG01 Cuenta no admite Adeudos Directos 10 20
                    return CodigosDesaplicado.NO_ADMITE_ADEUDO_DIRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AG02", motivo)) {
                    // AG02 Código de operación incorrecto 18 28
                    return CodigosDesaplicado.COD_OPERACION_INCORRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AM04", motivo)) {
                    // AM04 Saldo insuficiente 1 11
                    return CodigosDesaplicado.INCORRIENTE.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("AM05", motivo)) {
                    // AM05 Operación duplicada 7 17
                    return CodigosDesaplicado.ADEUDO_DUPLICADO_FDATOS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("BE01", motivo)) {
                    // BE01 Titular de la cuenta de cargo no coincide con el deudor 19 29
                    return CodigosDesaplicado.TITULAR_NO_DEUDOR.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("FF01", motivo)) {
                    // FF01 Formato no válido 21 31
                    return CodigosDesaplicado.FORMATO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MD01", motivo)) {
                    // MD01 Mandato no válido o inexistente 20 30
                    return CodigosDesaplicado.MANDATO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MD02", motivo)) {
                    // MD02 Faltan datos del mandato o son incorrectos 20 30
                    return CodigosDesaplicado.MANDATO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MD06", motivo)) {
                    // MD06 Operación autorizada no conforme 17 27
                    return CodigosDesaplicado.OPERACION_NO_CONFORME.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MD07", motivo)) {
                    // MD07 Deudor fallecido 11 21
                    return CodigosDesaplicado.DEUDOR_FALLECIDO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MS02", motivo)) {
                    // MS02 Razón no especificada por el cliente (orden del deudor) 12 22
                    return CodigosDesaplicado.CLIENTE_RAZON_NO_ESP.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("MS03", motivo)) {
                    // MS03 Razón no especificada por la entidad del deudor 13 23
                    return CodigosDesaplicado.ENTIDAD_RAZON_NO_ESP.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RC01", motivo)) {
                    // RC01 Identificador de la entidad incorrecto (BIC no válido) 14 24
                    return CodigosDesaplicado.BIC_INCORRECTO.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR01", motivo)) {
                    // RR01 Faltan identificación o cuenta del deudor. Razones regulatorias 16 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR02", motivo)) {
                    // RR02 Falta nombre o dirección del deudor. Razones regulatorias 16 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR03", motivo)) {
                    // RR03 Falta nombre o dirección del acreedor. Razones regulatorias 16 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("RR04", motivo)) {
                    // RR04 Razones regulatorias 16 26
                    return CodigosDesaplicado.RAZONES_REGULATORIAS.getCodigo();
                }
                if (StringUtils.equalsIgnoreCase("SL01", motivo)) {
                    // SL01 Servicios específicos ofrecidos por la entidad del deudor 15 25
                    return CodigosDesaplicado.SERVICIOS_ESPECIFICOS.getCodigo();
                }
                break;

            default:
                return CodigosDesaplicado.MOTIVO_NO_ESPECIFICADO.getCodigo();
        }
        return CodigosDesaplicado.MOTIVO_NO_ESPECIFICADO.getCodigo();
    }
}
