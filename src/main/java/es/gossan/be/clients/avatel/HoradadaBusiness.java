package es.gossan.be.clients.avatel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.log.business.LogCCBusiness;
import es.gossan.be.app.it.krill.business.IRESTKrillBusiness;
import es.gossan.be.app.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.be.app.pr.business.IIPDLogPRBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ModoFacturaEnum;
import es.gossan.common.dto.app.cc.abonados.AbonadoCodProvision;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.krillws.KrillCPEDTO;
import es.gossan.common.dto.app.it.krillws.KrillCustomerDTO;
import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;
import es.gossan.common.dto.app.pr.EstadosAccionesProgramadas;
import es.gossan.common.dto.app.pr.IPDEstados;
import es.gossan.common.dto.app.pr.IPDLogPRDTO;
import es.gossan.common.dto.app.pr.TipoAccionProgramada;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.clients.horadada.ContratarInternetPorDiaDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.validate.EmailValidator;

@Component("horadadaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class HoradadaBusiness implements IHoradadaBusiness {

    private static final String JSON_COD_CLIENTE = "COD_CLIENTE";
    private static final String JSON_FEC_HASTA = "FEC_HASTA";
    private static final String JSON_KRILL_ID = "ID";

    private static final Logger logger = Logger.getLogger(HoradadaBusiness.class);

    public static final String TOKEN_IPD_FEC_INI = "%FEC_INI%";
    public static final String TOKEN_IPD_FEC_FIN = "%FEC_FIN%";
    public static final String TOKEN_IPD_DIAS = "%DIAS%";

    @Autowired
    private IIPDLogPRBusiness ipdLogPRBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    @Autowired
    private IRESTKrillBusiness krillBusiness;
    @Autowired
    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;
    @Autowired
    private IClientesBIBusiness clientesBIBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public void contratarInternetPorDia(ContratarInternetPorDiaDTO dto) throws RuleException, BusinessException, ApiException {
        ClienteCCDTO cliente = null;
        ParamGSDTO param = null;
        final Integer diasMin; // día minimo que se puede contratar.
        final Integer diasMax; // días máximo que se puede contratar.
        final IncidenciasPasosSPDTO tipoIncidencia = new IncidenciasPasosSPDTO();

        // validar
        if (StringUtils.isBlank(dto.getNif()) || dto.getFecDesde() == null || dto.getFecHasta() == null || dto.getImporte() == null

                || (dto.getCodCliente() != null && dto.getCodCliente() > 9999999999l)

                || (dto.getNif().length() > 99)

                || (dto.getConcepto() != null && dto.getConcepto().length() > 499)

                || (dto.getDias() != null && dto.getDias() > 999)

                || (dto.getDireccion() != null && dto.getDireccion().length() > 499)

                || (dto.getEmail() != null && dto.getEmail().length() > 399)

                || (dto.getImporte() > 9999999999l)

                || (dto.getNombre() != null && dto.getNombre().length() > 199)

                || (dto.getTelefono() != null && dto.getTelefono().length() > 99))

            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));

        // 0 Inicializar

        IPDLogPRDTO logDTO = new IPDLogPRDTO();
        logDTO.setTxtIdFiscal(StringUtils.trim(dto.getNif()));
        logDTO.setCodCliente(dto.getCodCliente());
        logDTO.setNombre(StringUtils.trim(dto.getNombre()));
        logDTO.setDireccion(StringUtils.trim(dto.getDireccion()));
        logDTO.setTelefono(StringUtils.trim(dto.getTelefono()));
        logDTO.setFecDesde(dto.getFecDesde());
        logDTO.setFecHasta(dto.getFecHasta());
        logDTO.setNumDias(dto.getDias());
        logDTO.setPrecio(dto.getImporte());
        logDTO.setConcepto(StringUtils.trim(dto.getConcepto()));
        logDTO.setEmail(StringUtils.trim(dto.getEmail()));
        logDTO.setIndEstado(IPDEstados.ERROR_CONTRATAR.getValue());
        // private Long codAccion;
        // private Long codIncidencia;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_MIN_DIAS);
        diasMin = Integer.parseInt(param.getValor());

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_MAX_DIAS);
        diasMax = Integer.parseInt(param.getValor());
        /*
         * Valores por defecto en la creación de la incidencia. Razon de la Incidencia: ALTA Tipo de Trabajo: WEB IPD Asignación: ADMINISTRACIÓN
         * Prioridad: MEDIA
         */
        tipoIncidencia.setIncidencia(new IncidenciasSPDTO());
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_CLIENTE);
        tipoIncidencia.getIncidencia().setCliente(new ClienteCCDTO(Long.parseLong(param.getValor())));
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_TIPO);
        tipoIncidencia.setTipo(new TiposSPDTO(Long.parseLong(param.getValor())));
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_TRABAJO);
        tipoIncidencia.setTrabajo(new TrabajosSPDTO(Long.parseLong(param.getValor())));
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_ASIGNACIONES);
        tipoIncidencia.setAsignaciones(new ArrayList<>());
        for (String item : StringUtils.split(param.getValor(), ",")) {
            try {
                tipoIncidencia.getAsignaciones().add(new AsignacionesSPDTO(Long.parseLong(StringUtils.trim(item))));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_PRIORIDAD);
        tipoIncidencia.setPrioridad(new PrioridadesSPDTO(Long.parseLong(param.getValor())));

        // 1 localizar cliente
        if (dto != null && !StringUtils.isBlank(dto.getNif())) {
            List<ClienteCCDTO> list = null;
            ClienteCCDTO filtro = new ClienteCCDTO();
            filtro.setTxtIndfiscal(StringUtils.upperCase(dto.getNif()));
            if (dto.getCodCliente() != null) {
                filtro.setCodCliente(dto.getCodCliente());
            }
            list = clienteCCBusiness.buscarClienteIPD(filtro);
            if (list != null && !list.isEmpty() && list.size() == 1) {
                cliente = list.get(0);
            }
        }

        if (cliente == null) {
            // Crear incidencia cliente no encontrado...
            IncidenciasPasosSPDTO incidencia = crearIncidencia(cliente, tipoIncidencia, dto, "#Cliente no existe");
            logDTO.setCodIncidencia(incidencia.getIncidencia().getId());
            incidencia = null;
        } else {
            // 2 validaciones
            if (dto.getFecDesde() == null || dto.getFecHasta() == null || dto.getFecHasta().before(dto.getFecDesde())
                    || dto.getFecDesde().before(UtilsEnum.instance.addDate(new Date(), diasMin))
                    || dto.getFecHasta().after(UtilsEnum.instance.addDate(dto.getFecDesde(), diasMax)) || dto.getImporte() == null
                    || dto.getImporte().doubleValue() <= 0 || (!StringUtils.isBlank(dto.getConcepto()) && dto.getConcepto().trim().length() > 500)
                    || (dto.getDias() != null && (dto.getDias().intValue() <= 0 || dto.getDias().intValue() > diasMax))) {
                // Crear inidencia cliente, datos de entrada incorrectos.
                IncidenciasPasosSPDTO incidencia = crearIncidencia(cliente, tipoIncidencia, dto,
                        "#Datos Incorrectos \n Rango Contratación [Min: " + String.valueOf(diasMin) + " Max: " + String.valueOf(diasMax) + "]");
                logDTO.setCodIncidencia(incidencia.getIncidencia().getId());
                incidencia = null;
            } else {

                // actualizar cliente
                if (!StringUtils.isBlank(logDTO.getEmail()) && EmailValidator.instance.validarMail(logDTO.getEmail())) {
                    if (!StringUtils.containsIgnoreCase(cliente.getTxtEmail(), logDTO.getEmail())) {
                        cliente = clienteCCBusiness.findById(cliente);
                        if (EmailValidator.instance.validarMail(cliente.getTxtEmail())) {
                            if (StringUtils.isBlank(cliente.getTxtEmail())) {
                                cliente.setTxtEmail(logDTO.getEmail());
                            } else {
                                cliente.setTxtEmail(cliente.getTxtEmail() + UtilsEnum.TOKEN_PTOCOMA + logDTO.getEmail());
                            }
                            clienteCCBusiness.modify(cliente);
                        }
                    }
                }

                // 3 Creamos la factura
                Long idFactura = null;

                try {
                    idFactura = crearFactura(dto, cliente, tipoIncidencia);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

                if (idFactura == null) {
                    // Crear incidencia , no se pudo generar factura.
                    IncidenciasPasosSPDTO incidencia = crearIncidencia(cliente, tipoIncidencia, dto, "#Imposible generar factura");
                    logDTO.setCodIncidencia(incidencia.getIncidencia().getId());
                }
                // 4 validamos no exista solape
                List<IPDLogPRDTO> listadoContrataciones = null;
                IPDLogPRDTO filtro = new IPDLogPRDTO();
                filtro.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
                filtro.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
                filtro.setTxtIdFiscal(dto.getNif());
                listadoContrataciones = ipdLogPRBusiness.find(filtro);
                if (listadoContrataciones != null && !listadoContrataciones.isEmpty()) {
                    // Crear incidiencia solapamiento
                    StringBuilder sbuild = new StringBuilder("#Contrato con Solapamiento\n Contrataciones: \n");
                    SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);
                    for (IPDLogPRDTO item : listadoContrataciones)
                        sbuild.append(" Acción: ").append(item.getId()).append(" ").append(" Fecha [").append(sdf.format(item.getFecDesde()))
                                .append(" - ").append(sdf.format(item.getFecHasta())).append("]").append("\n");
                    IncidenciasPasosSPDTO incidencia = crearIncidencia(cliente, tipoIncidencia, dto, sbuild.toString());
                    logDTO.setCodIncidencia(incidencia.getIncidencia().getId());
                    incidencia = null;
                } else {
                    // 5 validamos que el cliente exista en krill
                    KrillCustomerDTO kcustomer = null;
                    try {
                        kcustomer = krillBusiness.readCustomer(String.valueOf(cliente.getId()));
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                    if (kcustomer == null) {
                        // error no existe krill
                        IncidenciasPasosSPDTO incidencia = crearIncidencia(cliente, tipoIncidencia, dto, "#Cliente no existe en Krill");
                        logDTO.setCodIncidencia(incidencia.getIncidencia().getId());
                        incidencia = null;
                    } else {
                        if (kcustomer.getCpes() != null && kcustomer.getCpes().size() == 1) {
                            KrillCPEDTO kcpe = kcustomer.getCpes().get(0);
                            // 6 Ampliar contratación
                            boolean ampliacion = false;
                            if (kcpe.getCpe() != null && kcpe.getCpe().isActive() && kcpe.getCpe().getExpiration_date() != null) {
                                GregorianCalendar fhasta = new GregorianCalendar();
                                fhasta.setTime(kcpe.getCpe().getExpiration_date());
                                fhasta.add(GregorianCalendar.DAY_OF_YEAR, 1);
                                if (UtilsEnum.instance.equalsObject(fhasta.getTime(), dto.getFecDesde())) {
                                    kcpe.getCpe().setExpiration_date(dto.getFecHasta());
                                    krillBusiness.updateCPE(kcpe);
                                    ampliacion = true;
                                }
                            }
                            if (!ampliacion) {
                                // 7 Programar la tarea
                                AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
                                accion.setCodProvision(AbonadoCodProvision.KRILL.value());
                                accion.setFecEjecucion(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
                                accion.setIndAccion(TipoAccionProgramada.ACTIVAR.getId());
                                accion.setIndAjuste(0);
                                Map<String, Object> jsonMap = new HashMap<>();
                                jsonMap.put(JSON_KRILL_ID, kcpe.getCpe().getId());
                                jsonMap.put(JSON_FEC_HASTA, dto.getFecHasta());
                                jsonMap.put(JSON_COD_CLIENTE, cliente.getId());
                                ObjectMapper mapper = new ObjectMapper();
                                mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
                                try {
                                    accion.setTxtRequest(mapper.writeValueAsString(jsonMap));
                                } catch (JsonProcessingException e) {
                                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                                }
                                accion = accionesProgramadasPRBusiness.create(accion);

                                logDTO.setCodAccion(accion.getId());
                                if (idFactura != null)
                                    logDTO.setIndEstado(IPDEstados.CONTRATACION_PROGRAMADA.getValue());
                                else
                                    logDTO.setIndEstado(IPDEstados.CONTRATACION_PROGRAMADA_INCIDENCIA.getValue());
                            } else {
                                if (idFactura != null)
                                    logDTO.setIndEstado(IPDEstados.CONTRATACION_AMPLIACION.getValue());
                                else
                                    logDTO.setIndEstado(IPDEstados.CONTRATACION_AMPLIACION_INCIDENCIA.getValue());
                            }
                        } else {
                            // error varios cpes o sin cpes
                            IncidenciasPasosSPDTO incidencia = crearIncidencia(cliente, tipoIncidencia, dto, "#Varios CPE");
                            logDTO.setCodIncidencia(incidencia.getIncidencia().getId());
                            incidencia = null;
                        }
                    }

                }
            }
        }

        ipdLogPRBusiness.create(logDTO);
    }

    private Long crearFactura(ContratarInternetPorDiaDTO dto, ClienteCCDTO cliente, IncidenciasPasosSPDTO tipoIncidencia)
            throws BusinessException, RuleException, ApiException {

        Long idFactura = null;
        FacturaBIDTO fd = new FacturaBIDTO();

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_COD_CONCEPTO);
        final Long codConcepto = Long.parseLong(param.getValor());
        param = null;

        FacturaConceptoBIDTO concepto = new FacturaConceptoBIDTO();
        concepto.setCodConcepto(codConcepto);
        if (!StringUtils.isBlank(dto.getConcepto())) {
            concepto.setDesConcepto(dto.getConcepto());
        } else {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_DESC_CONCEPTO);
            concepto.setDesConcepto(param.getValor());
            param = null;
        }

        concepto.setDesConcepto(
                StringUtils.replace(
                        StringUtils.replace(
                                StringUtils.replace(concepto.getDesConcepto(), TOKEN_IPD_DIAS,
                                        dto.getDias() != null ? String.valueOf(dto.getDias()) : ""),
                                TOKEN_IPD_FEC_FIN, new SimpleDateFormat(GosFormatter.Date.DAY_MONTH_FORMAT).format(dto.getFecHasta())),
                        TOKEN_IPD_FEC_INI, new SimpleDateFormat(GosFormatter.Date.DAY_MONTH_FORMAT).format(dto.getFecDesde())));

        ClientesBIDTO bcliente = clientesBIBusiness.findById(new ClientesBIDTO(cliente.getCodCliente()));
        fd.setCodCliente(cliente.getId());
        fd.setId(null);
        fd.setNumFactura(null);
        fd.setFecVencimiento(new Date());
        fd.setFecEmision(new Date());
        fd.setModoFactura(ModoFacturaEnum.INMEDIATA.getValue());
        List<FacturaConceptoBIDTO> c = new ArrayList<FacturaConceptoBIDTO>();
        concepto.setFactura(fd);
        concepto.setNumUnidades(1d);
        concepto.setImpConcepto(dto.getImporte() / 1.21);
        c.add(concepto);
        idFactura = facturaBIBusiness.crearFactura(bcliente, fd, c, LogCCBusiness.OPERACION.CREAR_FACTURA);
        if (idFactura != null) {
            try {
                Thread.sleep(500);// damos tiempo al binario para el commit;

                // pasamos a cobros, pagamos..
                facturaBIBusiness.pagar(new FacturaBIDTO(idFactura), CodigoProcesoPagoEnum.PAYPAL, "IPD");

            } catch (Exception ex) {// nos comemos la excepción para no llegue arriba y tire la tx por esto.
                logger.error(ex.getMessage(), ex);
                crearIncidencia(cliente, tipoIncidencia, dto, "#Error al pasar Factura a cobro");
            }
        }
        return idFactura;
    }

    private IncidenciasPasosSPDTO crearIncidencia(ClienteCCDTO cliente, IncidenciasPasosSPDTO incidenciaTipo, ContratarInternetPorDiaDTO ipd,
            String error) throws RuleException, BusinessException, ApiException {
        SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);
        IncidenciasPasosSPDTO dto = new IncidenciasPasosSPDTO();
        dto.setIncidencia(new IncidenciasSPDTO());
        dto.setAsignaciones(new ArrayList<AsignacionesSPDTO>(incidenciaTipo.getAsignaciones()));
        dto.setEstado(new EstadosSPDTO(EstadosSPEnum.INICIAL.getValue()));
        dto.setTipo(incidenciaTipo.getTipo());
        dto.setTrabajo(incidenciaTipo.getTrabajo());
        dto.setPrioridad(incidenciaTipo.getPrioridad());
        if (cliente != null) {
            dto.getIncidencia().setCliente(cliente);
        } else {
            dto.getIncidencia().setCliente(incidenciaTipo.getIncidencia().getCliente());
        }
        StringBuilder description = new StringBuilder(error).append("\n");
        if (ipd != null) {
            description.append("Nif: ").append(ipd.getNif()).append("\n");
            description.append("CodCliente: ").append(ipd.getCodCliente()).append("\n");
            description.append("Nombre: ").append(ipd.getNombre()).append("\n");
            description.append("Direccion: ").append(ipd.getDireccion()).append("\n");
            description.append("Telefono: ").append(ipd.getTelefono()).append("\n");
            description.append("Email: ").append(ipd.getEmail()).append("\n");
            description.append("FecDesde: ").append(sdf.format(ipd.getFecDesde())).append("\n");
            description.append("FecHasta: ").append(sdf.format(ipd.getFecHasta())).append("\n");
            description.append("Dias: ").append(ipd.getDias()).append("\n");
            description.append("Importe: ").append(ipd.getImporte()).append("\n");
            description.append("Concepto: ").append(ipd.getConcepto()).append("\n");
        }
        dto.setTxtDescripcion(description.toString());

        return incidenciasPasosSPBusiness.create(dto);
    }

    @Override
    @Transactional(propagation = Propagation.NEVER)
    public void activarInternetPorDia() throws RuleException, BusinessException, ApiException {
        ParamGSDTO param = null;
        // Recuperar el listado de operaciones
        AccionesProgramadasPRDTO filter = new AccionesProgramadasPRDTO();
        filter.setCodProvision(AbonadoCodProvision.KRILL.value());
        filter.setFecEjecucion(UtilsEnum.instance.limpiarFecha(new Date()));
        filter.setFiltrarNoEjecutada(Boolean.TRUE);
        List<AccionesProgramadasPRDTO> list = accionesProgramadasPRBusiness.find(filter);
        String profile = "";

        if (list != null && !list.isEmpty()) {
            KrillCPEDTO krilldevice = null;
            Map<String, Object> jsonMap = null;
            final IncidenciasPasosSPDTO tipoIncidencia = new IncidenciasPasosSPDTO();

            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

            // inicializamos incidencias por si hay que crearlas
            tipoIncidencia.setIncidencia(new IncidenciasSPDTO());
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_CLIENTE);
            tipoIncidencia.getIncidencia().setCliente(new ClienteCCDTO(Long.parseLong(param.getValor())));
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_TIPO);
            tipoIncidencia.setTipo(new TiposSPDTO(Long.parseLong(param.getValor())));
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_TRABAJO);
            tipoIncidencia.setTrabajo(new TrabajosSPDTO(Long.parseLong(param.getValor())));
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_ASIGNACIONES);
            tipoIncidencia.setAsignaciones(new ArrayList<>());
            for (String item : StringUtils.split(param.getValor(), ",")) {
                try {
                    tipoIncidencia.getAsignaciones().add(new AsignacionesSPDTO(Long.parseLong(StringUtils.trim(item))));
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_INCIDENCIA_PRIORIDAD);
            tipoIncidencia.setPrioridad(new PrioridadesSPDTO(Long.parseLong(param.getValor())));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IPD_PROFILE);
            profile = param.getValor();
            param = null;

            for (AccionesProgramadasPRDTO accion : list) {
                accion.setIndError(EstadosAccionesProgramadas.ERROR.getValue());
                try {
                    jsonMap = mapper.readValue(accion.getTxtRequest(), new TypeReference<Map<String, Object>>() {
                    });
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    jsonMap = null;
                }
                // comprobar que existe en krill
                if (jsonMap != null) {
                    try {
                        krilldevice = krillBusiness.readCPE(String.valueOf(jsonMap.get(JSON_KRILL_ID)));
                    } catch (BusinessException e) {
                        krilldevice = null;
                        logger.error(e.getMessage(), e);
                    }
                }
                if (krilldevice != null) {
                    try {
                        krilldevice.getCpe().setActive(Boolean.TRUE);
                        krilldevice.getCpe().setAccess(Boolean.TRUE);
                        krilldevice.getCpe().setProfile(profile);
                        krilldevice.getCpe().setExpiration_date(new Date((Long) jsonMap.get(JSON_FEC_HASTA)));
                        krillBusiness.updateCPE(krilldevice);

                        accion.setIndError(EstadosAccionesProgramadas.OK.getValue());
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        ClienteCCDTO cliente = null;
                        if (jsonMap != null) {
                            cliente = new ClienteCCDTO((Long) jsonMap.get(JSON_COD_CLIENTE));
                        }
                        try {
                            crearIncidencia(cliente, tipoIncidencia, null,
                                    "#Error al activar CPE, comunicación con krill.\nCódigo acción: " + String.valueOf(accion.getId()));
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                        }
                    }
                } else {
                    ClienteCCDTO cliente = null;
                    if (jsonMap != null) {
                        cliente = new ClienteCCDTO(((Integer) jsonMap.get(JSON_COD_CLIENTE)).longValue());
                    }
                    try {
                        crearIncidencia(cliente, tipoIncidencia, null,
                                "#Error al activar CPE, no encontrado.\nCódigo acción: " + String.valueOf(accion.getId()));
                    } catch (Exception e) {
                        logger.error(e.getMessage(), e);
                    }
                }

                try {
                    accionesProgramadasPRBusiness.modify(accion);
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

            }
        }
    }

}
