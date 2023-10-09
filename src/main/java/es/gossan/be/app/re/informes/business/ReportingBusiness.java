package es.gossan.be.app.re.informes.business;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.sql.Connection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.support.nativejdbc.C3P0NativeJdbcExtractor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.be.app.cc.atributos.business.ICATClienteBusiness;
import es.gossan.be.app.cc.atributos.business.IGRPImpresionBusiness;
import es.gossan.be.app.co.cajas.business.ICajasCOBusiness;
import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.app.ge.data.business.ITecnologiaGEBusiness;
import es.gossan.be.app.ge.direccion.business.ILocalidadGEBusiness;
import es.gossan.be.app.ge.direccion.business.IProvinciaGEBusiness;
import es.gossan.be.app.ra.tarificacion.business.IPlanTarifRABusiness;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.it.external.IExternalFunctionsBusiness;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.common.dto.app.co.cajas.CajasCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.TecnologiaGEDTO;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.ra.tarificacion.PlanTarifRADTO;
import es.gossan.common.dto.app.re.informes.FieldItemDTO;
import es.gossan.common.dto.app.re.informes.FieldTypeParser;
import es.gossan.common.dto.app.re.informes.InformesREDTO;
import es.gossan.common.dto.app.re.informes.LogReportDTO;
import es.gossan.common.dto.app.re.informes.ReportingDTO;
import es.gossan.common.dto.app.re.informes.TipoReportingEnum;
import es.gossan.common.dto.core.ItemDTO;
import es.gossan.common.dto.core.StreamDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;

@Component("reportingBusiness")
@RequestScope
@Transactional(propagation = Propagation.SUPPORTS)
public class ReportingBusiness implements IReportingBusiness, Serializable {

    public static final String PARAMETRO_DOMINIO = "DOMINIOS";

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5318110948360688212L;
    private static final Logger logger = Logger.getLogger(ReportingBusiness.class);

    @Autowired
    private ContextApp contextApp;

    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;
    @Autowired
    private ILogReportingBusiness logReportingBusiness;
    @Autowired
    @Qualifier("dataSource")
    private DataSource dataSource;
    @Autowired
    private IInformesREBusiness informesREBusiness;
    @Autowired
    private ICATClienteBusiness catClienteBusiness;
    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    @Autowired
    private IGRPImpresionBusiness grpImpresionBusiness;
    @Autowired
    private ICajasCOBusiness cajasCOBusiness;
    @Autowired
    private ILocalidadGEBusiness localidadGEBusiness;
    @Autowired
    private IProvinciaGEBusiness provinciaGEBusiness;
    @Autowired
    private ITecnologiaGEBusiness tecnologiaGEBusiness;
    @Autowired
    private IPlanTarifRABusiness planTarifRABusiness;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private IExternalFunctionsBusiness externalFunctionsBusiness;

    private boolean logInformesDDBB;

    @PostConstruct
    public void init() {
        ParamGSDTO param;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_LOG_INFORMES);
            logInformesDDBB = param != null && !StringUtils.isBlank(param.getValor());
            param = null;
        } catch (BusinessException e) {
            logInformesDDBB = false;
            logger.error(e.getMessage(), e);
        }
    }

    private Date fechaLimiteMostrarPeriodosCombo() throws BusinessException {
        ParamGSDTO param;
        Integer diasLimite;
        GregorianCalendar gc = new GregorianCalendar();

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NUMERO_DIAS_LIMITE_MOSTRAR_PERIODOS_COMBO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            diasLimite = Integer.parseInt(param.getValor());
        } else {
            diasLimite = 365;
        }

        gc.add(GregorianCalendar.DAY_OF_YEAR, diasLimite);

        return UtilsEnum.instance.limpiarFecha(gc.getTime());
    }

    /**
     * primero busca el flujo en dto.istream si es null busca el fichero e intentar cargarlo.
     * 
     * @throws ApiException
     */
    @Override
    public ReportingDTO obtenerParametros(ReportingDTO dto) throws BusinessException, ApiException {
        InputStream is = null;
        File file = null;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        boolean valido = false;

        List<PeriodosBIDTO> listPeriodos = null;
        List<ItemDTO<Object>> periodos = null;

        List<FormaPagoCODTO> listFormaPago = null;
        List<ItemDTO<Object>> formasPago = null;

        List<GRPImpresionDTO> listGRPImpresion = null;
        List<ItemDTO<Object>> GRPImpresiones = null;

        List<CATClienteDTO> listCATCliente = null;
        List<ItemDTO<Object>> CATClientes = null;

        List<CajasCODTO> listCajas = null;
        List<ItemDTO<Object>> Cajas = null;

        List<LocalidadGEDTO> listLocalidad = null;
        List<ItemDTO<Object>> Localidades = null;

        List<ProvinciaGEDTO> listProvincia = null;
        List<ItemDTO<Object>> Provincias = null;

        List<TecnologiaGEDTO> listTecnologia = null;
        List<ItemDTO<Object>> Tecnologias = null;

        List<PlanTarifRADTO> listPlanTarifario = null;
        List<ItemDTO<Object>> PlanesTarifarios = null;

        try {
            if (dto != null) {

                if (dto.getIstream() != null) {
                    is = dto.getIstream();
                    valido = true;
                } else {
                    if (!StringUtils.isBlank(dto.getUrlFile())) {
                        file = new File(dto.getUrlFile());
                        if (file.isFile()) {
                            valido = true;
                        }
                    }
                }

                if (valido) {
                    List<FieldItemDTO> list = null;
                    IReportingParser iparser = null;

                    if (is != null) {
                        iparser = ReportingParserFacade.instance.getParser(is, contextApp.getRequestLocale());
                    } else {
                        iparser = ReportingParserFacade.instance.getParser(file, contextApp.getRequestLocale());
                    }

                    if (iparser != null) {
                        list = iparser.parserData();
                        // esta clase ya no la usaremos para parsear los datos de procesos de impresion.
                        // if (Boolean.TRUE.equals(paramTag)) {
                        // list = iparser.parserData();
                        // } else {
                        // list = iparser.parserControl();
                        // }
                    } else {
                        throw new BusinessException("Error al parsear, el fichero existe?", "Parser null");
                    }

                    iparser = null;

                    if (list != null && !list.isEmpty()) {

                        for (FieldItemDTO fitem : list) {
                            if (fitem.getMode() == FieldTypeParser.COMBO.ordinal()) {// tipo combo

                                if (StringUtils.indexOfIgnoreCase(fitem.getName(), "CODPERIODO") > -1
                                        || StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_PERIODO") > -1) {

                                    if (periodos == null) {
                                        PeriodosBIDTO filtro = new PeriodosBIDTO();
                                        filtro.setIndMostrar(1);
                                        filtro.setFechaLimite(this.fechaLimiteMostrarPeriodosCombo());
                                        try {
                                            periodos = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                periodos.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listPeriodos = periodosBIBusiness.find(filtro);

                                            if (listPeriodos != null && !listPeriodos.isEmpty()) {
                                                for (PeriodosBIDTO item : listPeriodos) {
                                                    periodos.add(new ItemDTO<Object>(item.getId(),
                                                            utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                                                    String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()),
                                                                    sdf.format(item.getFecHasta()))));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(periodos);
                                } else if (StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_FORMAPAGO") > -1) {
                                    if (formasPago == null) {
                                        try {
                                            formasPago = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                formasPago.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listFormaPago = formaPagoCOBusiness.find(new FormaPagoCODTO());

                                            if (listFormaPago != null && !listFormaPago.isEmpty()) {
                                                for (FormaPagoCODTO item : listFormaPago) {
                                                    formasPago.add(new ItemDTO<Object>(item.getId(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(formasPago);
                                } else if (StringUtils.equalsIgnoreCase("COD_GRP_IMPRESION", fitem.getName())) {
                                    if (GRPImpresiones == null) {
                                        try {
                                            GRPImpresiones = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                GRPImpresiones.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listGRPImpresion = grpImpresionBusiness.find(new GRPImpresionDTO());

                                            if (listGRPImpresion != null && !listGRPImpresion.isEmpty()) {
                                                for (GRPImpresionDTO item : listGRPImpresion) {
                                                    GRPImpresiones.add(new ItemDTO<Object>(item.getId(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(GRPImpresiones);
                                } else if (StringUtils.equalsIgnoreCase("COD_CAT_CLIENTE", fitem.getName())) {
                                    if (CATClientes == null) {
                                        try {
                                            CATClientes = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                CATClientes.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listCATCliente = catClienteBusiness.find(new CATClienteDTO());

                                            if (listCATCliente != null && !listCATCliente.isEmpty()) {
                                                for (CATClienteDTO item : listCATCliente) {
                                                    CATClientes.add(new ItemDTO<Object>(item.getId(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(CATClientes);
                                } else if (StringUtils.equalsIgnoreCase("COD_CAJA", fitem.getName())) {
                                    if (Cajas == null) {
                                        try {
                                            Cajas = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                Cajas.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listCajas = cajasCOBusiness.find(new CajasCODTO());

                                            if (listCajas != null && !listCajas.isEmpty()) {
                                                for (CajasCODTO item : listCajas) {
                                                    Cajas.add(new ItemDTO<Object>(item.getId(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(Cajas);
                                } else if (StringUtils.equalsIgnoreCase("COD_LOCALIDAD", fitem.getName())) {
                                    if (Localidades == null) {
                                        try {
                                            Localidades = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                Localidades.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listLocalidad = localidadGEBusiness.find(new LocalidadGEDTO());

                                            if (listLocalidad != null && !listLocalidad.isEmpty()) {
                                                for (LocalidadGEDTO item : listLocalidad) {
                                                    Localidades.add(new ItemDTO<Object>(item.getId(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(Localidades);
                                } else if (StringUtils.equalsIgnoreCase("COD_PROVINCIA", fitem.getName())) {
                                    if (Provincias == null) {
                                        try {
                                            Provincias = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                Provincias.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listProvincia = provinciaGEBusiness.find(new ProvinciaGEDTO());

                                            if (listProvincia != null && !listProvincia.isEmpty()) {
                                                for (ProvinciaGEDTO item : listProvincia) {
                                                    Provincias.add(new ItemDTO<Object>(item.getId(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(Provincias);
                                } else if (StringUtils.equalsIgnoreCase("COD_TECNOLOGIA", fitem.getName())) {
                                    if (Tecnologias == null) {
                                        try {
                                            Tecnologias = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                Tecnologias.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listTecnologia = tecnologiaGEBusiness.find(new TecnologiaGEDTO());

                                            if (listTecnologia != null && !listTecnologia.isEmpty()) {
                                                for (TecnologiaGEDTO item : listTecnologia) {
                                                    Tecnologias.add(new ItemDTO<Object>(item.getId(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(Tecnologias);
                                } else if (StringUtils.equalsIgnoreCase("COD_PLAN_TARIFARIO", fitem.getName())) {
                                    if (PlanesTarifarios == null) {
                                        try {
                                            PlanesTarifarios = new ArrayList<>();

                                            if (!fitem.isRequired()) {
                                                PlanesTarifarios.add(new ItemDTO<Object>(0, ""));
                                            }

                                            listPlanTarifario = planTarifRABusiness.find(new PlanTarifRADTO());

                                            if (listPlanTarifario != null && !listPlanTarifario.isEmpty()) {
                                                for (PlanTarifRADTO item : listPlanTarifario) {
                                                    PlanesTarifarios.add(new ItemDTO<Object>(item.getCodPlantarif(), item.getName()));
                                                }
                                            }
                                        } catch (RuleException e) {
                                            throw new BusinessException(e.getMessage(), e);
                                        }
                                    }

                                    fitem.setList(PlanesTarifarios);
                                }
                            }
                        }
                    }
                    dto.setFieldItem(list);
                } else {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                            "ReportingBusiness: obtenerParametros. Flujo de entrada vacio.");
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                        "ReportingBusiness: obtenerParametros. Parametros incorrectos.");
            }
        } catch (ReportingException e) {

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return dto;
    }

    public String obtenerQuery(ReportingDTO dto) throws BusinessException {
        InputStream is = null;
        File file = null;
        boolean valido = false;
        String query;

        try {
            if (dto != null) {

                if (dto.getIstream() != null) {
                    is = dto.getIstream();
                    valido = true;
                } else {
                    if (!StringUtils.isBlank(dto.getUrlFile())) {
                        file = new File(dto.getUrlFile());
                        if (file.isFile()) {
                            valido = true;
                        }
                    }
                }

                if (valido) {
                    IReportingParser iparser = null;

                    if (is != null) {
                        iparser = ReportingParserFacade.instance.getParser(is, contextApp.getRequestLocale());
                    } else {
                        iparser = ReportingParserFacade.instance.getParser(file, contextApp.getRequestLocale());
                    }
                    if (iparser != null) {
                        query = iparser.parserQuery();
                    } else {
                        throw new BusinessException("Error al parsear, el fichero existe?", "Parser null");
                    }

                } else {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                            "ReportingBusiness: obtenerParametros. Flujo de entrada vacio.");
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(),
                        "ReportingBusiness: obtenerParametros. Parametros incorrectos.");
            }
        } catch (ReportingException e) {

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return query;
    }

    @Override
    public StreamDTO generarInforme(ReportingDTO dto) throws BusinessException, RuleException, ApiException {
        StreamDTO stream = null;
        ReportingDTO data = null;
        if (dto != null && !StringUtils.isBlank(dto.getName())) {
            try {
                data = new ReportingDTO();
                data.setName(dto.getName());
                data.setTipo(dto.getTipo());
                InformesREDTO informe = informesREBusiness.findById(new InformesREDTO(dto.getName(), null));
                if (informe != null) {
                    dto.setJasper(StringUtils.contains(informe.getInforme(), "jasperReport"));
                    data.setFieldItem(ReportingParserFacade.instance
                            .getParser(new ByteArrayInputStream(informe.getInforme().getBytes(Charset.forName("UTF-8"))),
                                    contextApp.getRequestLocale())
                            .parserData());
                    if (data.getFieldItem() != null && !data.getFieldItem().isEmpty()) {
                        InformesREDTO infoFiltro = new InformesREDTO();
                        InformesREDTO infovalue = null;
                        for (FieldItemDTO item : data.getFieldItem()) {

                            if (item.isSubreport()) {
                                logger.info("###> CARGANDO SUBINFORME " + String.valueOf(item.getValue()));
                                infoFiltro.setFichero(item.getValue());
                                infovalue = informesREBusiness.findById(infoFiltro);
                                if (infovalue == null || infovalue.getInforme() == null) {
                                    logger.info("###> NO EXISTE");
                                } else {
                                    item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                                }
                            } else {

                                setValue(item, dto.getFieldItem());
                            }
                        }
                    }

                    data.setIstream(new ByteArrayInputStream(informe.getInforme().getBytes(Charset.forName("UTF-8"))));
                    stream = genRerportStream(data);
                }
            } catch (ReportingException re) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
            }

        }
        return stream;
    }

    private void setValue(FieldItemDTO item, List<FieldItemDTO> list) {
        if (list != null && !list.isEmpty()) {
            for (FieldItemDTO ele : list) {
                if (StringUtils.equals(ele.getName(), item.getName())) {
                    if (ele.getClase() != null && ele.getClase() == InputStream.class) {
                        item.setIs(ele.getIs());
                    } else {
                        item.setValue(ele.getValue());
                    }
                    break;
                }
            }
        }
    }

    public StreamDTO genRerportStream(ReportingDTO dto) throws BusinessException {

        StreamDTO stream = null;
        Connection conn = null;
        Connection connNative = null;
        LogReportDTO log = new LogReportDTO();
        log.setError(1);

        if (dto != null && dto.getIstream() != null && dto.getTipo() != null) {
            try {
                byte[] data = null;
                conn = dataSource.getConnection();
                connNative = new C3P0NativeJdbcExtractor().getNativeConnection(C3P0NativeJdbcExtractor.getRawConnection(conn));

                // if (dsManager.getDataSource() instanceof BasicDataSource) {
                // DelegatingConnection dcon = new DelegatingConnection(conn);
                // conn = dcon.getInnermostDelegate();
                // }
                log.setTxtNombre(dto.getName());
                log.setNumIni(String.valueOf(System.currentTimeMillis()));
                log.setTxtUser(contextApp.getUser().getUsername());
                log.setTipo(Constantes.TipoLogReportingEnum.INFORME);

                anyadirDominio(dto);

                if (dto.getJasper() == null)
                    data = ReportingParserFacade.instance.getParser(dto.getIstream(), contextApp.getRequestLocale()).generar(connNative,
                            dto.getTipo(), dto.getFieldItem());
                else
                    data = ReportingParserFacade.instance.getParser(dto.getIstream(), contextApp.getRequestLocale(), dto.getJasper())
                            .generar(connNative, dto.getTipo(), dto.getFieldItem());
                if (data != null) {
                    stream = new StreamDTO(data, dto.getTipo().getContentType(), dto.getName());
                }

                connNative = null;
                log.setError(data != null && data.length > 0 ? 0 : 1);
            } catch (ReportingException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception("Message: " + e.getMessage() + "; Informe: "
                        + (dto != null && !StringUtils.isBlank(dto.getName()) ? dto.getName() : "No especificado"), e));
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } finally {
                connNative = null;
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (Exception ex) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
                    }
                }
                try {
                    log.setNumFin(String.valueOf(System.currentTimeMillis()));
                    logger.info("##### Informe>>  " + String.valueOf(log.getTxtNombre()) + " # error: " + String.valueOf(log.getError()) + " # ini: "
                            + String.valueOf(log.getNumIni()) + " # fin: " + String.valueOf(log.getNumFin()));
                    if (logInformesDDBB) {
                        logReportingBusiness.addTrace(log);
                    }
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "ReportingBusiness: generarInforme. Parametros incorrectos.");
        }

        return stream;
    }

    /**
     * @param dto
     */
    void anyadirDominio(ReportingDTO dto) {
        GosUserDTO gu = contextApp.getUser();
        if (gu != null && gu.getDominios() != null && !gu.getDominios().isEmpty()) {
            if (dto.getFieldItem() == null) {
                dto.setFieldItem(new ArrayList<FieldItemDTO>());
            }
            StringBuilder sbuild = new StringBuilder();
            for (DomainDTO d : gu.getDominios()) {
                sbuild.append(d.getId()).append(",");
            }

            FieldItemDTO dom = null;
            for (FieldItemDTO ele : dto.getFieldItem()) {
                if (StringUtils.equalsIgnoreCase(ele.getName(), PARAMETRO_DOMINIO))
                    dom = ele;
            }
            if (dom != null) {
                dom.setValue(sbuild.substring(0, sbuild.length() - 1));
            } else {
                dom = new FieldItemDTO(888, PARAMETRO_DOMINIO, sbuild.substring(0, sbuild.length() - 1));
                dom.setClase(java.lang.String.class);
                dto.getFieldItem().add(dom);
            }
        } else {// no encuentra usuario.
            FieldItemDTO dom = null;
            for (FieldItemDTO ele : dto.getFieldItem()) {
                if (StringUtils.equalsIgnoreCase(ele.getName(), PARAMETRO_DOMINIO))
                    dom = ele;
            }
            if (dom != null) {// si existe a -1
                dom.setValue("-1");
            } else { // si no existe se añade
                dom = new FieldItemDTO(888, PARAMETRO_DOMINIO, "-1");
                dom.setClase(java.lang.String.class);
                dto.getFieldItem().add(dom);
            }
        }

    }

    @Override
    public StreamDTO generarRecibo(Long numFactInterno, String numFactura) throws ReportingException, RuleException, BusinessException, ApiException {
        if (externalFunctionsBusiness.isActive()) {
            return externalFunctionsBusiness.generarRecibo(numFactInterno, numFactura);
        } else {
            return generarReciboInforme(numFactInterno, numFactura);
        }
    }

    /**
     * Genera el recibo mediante informes en Datavision o Jasper
     * 
     * @param numFactInterno
     * @param numFactura
     * @return
     * @throws ReportingException
     * @throws RuleException
     * @throws BusinessException
     * @throws ApiException
     */
    private StreamDTO generarReciboInforme(Long numFactInterno, String numFactura)
            throws ReportingException, RuleException, BusinessException, ApiException {
        ReportingDTO repoDto = new ReportingDTO();
        StreamDTO recibo = null;

        if (numFactInterno != null) {

            InformesREDTO dto = new InformesREDTO();
            CATClienteDTO catcliente = catClienteBusiness.obtenerCatClientePorNumFactInterno(numFactInterno);

            if (catcliente != null && !StringUtils.isBlank(catcliente.getTxtInforme())) {
                dto.setFichero(StringUtils.trim(catcliente.getTxtInforme()));
            } else {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INFORME_RECIBO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    dto.setFichero(param.getValor());
                } else {
                    dto.setFichero("RECIBO.xml");
                }
            }
            dto = informesREBusiness.findById(dto);

            repoDto.setFieldItem(ReportingParserFacade.instance
                    .getParser(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))), contextApp.getRequestLocale())
                    .parserData());
            if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                InformesREDTO infoFiltro = new InformesREDTO();
                InformesREDTO infovalue = null;
                for (FieldItemDTO item : repoDto.getFieldItem()) {
                    if (StringUtils.equalsIgnoreCase(item.getName(), "factinterno")) {
                        item.setValue(String.valueOf(numFactInterno));
                    }

                    if (item.isSubreport()) {
                        logger.info("###> CARGANDO SUBINFORME " + String.valueOf(item.getValue()));
                        infoFiltro.setFichero(item.getValue());
                        infovalue = informesREBusiness.findById(infoFiltro);
                        if (infovalue == null || infovalue.getInforme() == null) {
                            logger.info("###> NO EXISTE");
                        } else {
                            item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                        }
                    }
                }
            }
            repoDto.setName(dto.getFichero());
            repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
            repoDto.setTipo(TipoReportingEnum.PDF);
            recibo = genRerportStream(repoDto);

            if (recibo != null) {
                String fileName = null;
                if (!StringUtils.isBlank(numFactura)) {
                    fileName = "F_" + String.valueOf(UtilsEnum.instance.limpiarTexto(numFactura));
                } else {
                    fileName = "F_" + String.valueOf(System.currentTimeMillis());
                }
                fileName += TipoReportingEnum.PDF.getExtension();

                recibo.setContentType(TipoReportingEnum.PDF.getContentType());
                recibo.setName(fileName);
            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_FACTURA_CLIENTES_IMPR_RECIBO));
            }
        }
        return recibo;
    }

}
