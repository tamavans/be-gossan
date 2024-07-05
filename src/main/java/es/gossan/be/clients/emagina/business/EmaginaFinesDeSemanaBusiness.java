package es.gossan.be.clients.emagina.business;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.app.bi.facturacion.business.ICargosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IPeriodosBIBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadoArticuloCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.be.app.mk.business.IServicioProvisionMKBusiness;
import es.gossan.be.app.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.system.communication.mail.business.ClienteMailBusiness;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoCodProvision;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServicioProvisionMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.app.pr.AccionesProgramadasPRDTO;
import es.gossan.common.dto.app.pr.TipoAccionProgramada;
import es.gossan.common.dto.app.pr.aeat.SistemasProvisionPRDTO;
import es.gossan.common.dto.clients.emagina.ContratacionDiaria;
import es.gossan.common.dto.clients.emagina.InfoContratacion;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.formatters.GosFormatter;

@Component("emaginaFinesDeSemanaBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EmaginaFinesDeSemanaBusiness implements IEmaginaFinesDeSemanaBusiness {

    private static final Logger logger = Logger.getLogger(EmaginaFinesDeSemanaBusiness.class);

    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IClienteMailBusiness clienteMailBusiness;
    @Autowired
    private IAbonadoArticuloCCBusiness abonadoArticuloCCBusiness;
    @Autowired
    private IServicioProvisionMKBusiness servicioProvisionMKBusiness;
    @Autowired
    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;
    @Autowired
    private ICargosBIBusiness cargosBIBusiness;
    @Autowired
    private IPeriodosBIBusiness periodosBIBusiness;
    @Autowired
    private IConceptosBIBusiness conceptosBIBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    @Autowired
    private IClientesBIBusiness clientesBIBusiness;

    @Override
    public void actualizarContratacionDiaria() throws RuleException, BusinessException, ApiException {
        ContratacionDiaria dispositivoContratacionDiaria = null;
        List<String> errores = new LinkedList<>();

        try {

            String felixTemplate = "";
            String felixTemplateNat = paramGSBusiness.obtenerValor(FinalParamGSEnum.PAQUETES_FINES_DE_SEMANA_TEMPLATE_BAJA);
            String felixTemplateNoNat = paramGSBusiness.obtenerValor(FinalParamGSEnum.PAQUETES_FINES_DE_SEMANA_TEMPLATE_BAJA_NO_NAT);
            Long codServicioNoNat = Long.parseLong(paramGSBusiness.obtenerValor(FinalParamGSEnum.PAQUETES_FINES_DE_SEMANA_SERVICIO_NO_NAT));

            Double importeServicio = Double.parseDouble(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_CONTRATACION_DIARIA_IMPORTE));
            Long conceptoCargo = Long.parseLong(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_CONTRATACION_DIARIA_CONCEPTO));

            // recuperamos periodo ??? o de forma individual?
            List<PeriodosBIDTO> listPeriodos = periodosBIBusiness
                    .obtenerPeriodoActualCiclo(new PeriodosBIDTO().setCodCicloObject(Constantes.CICLO.MENSUAL));
            if (listPeriodos == null || listPeriodos.isEmpty()) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se encuentra periodo!");
            }

            // preparamos el cargo extra.
            CargosBIDTO cargoContratacion = new CargosBIDTO();
            cargoContratacion.setConcepto(new ConceptosBIDTO(conceptoCargo));
            cargoContratacion.setPeriodo(listPeriodos.get(0));
            cargoContratacion.setImpCargo(importeServicio);
            listPeriodos = null;
            conceptoCargo = null;
            importeServicio = null;

            // recuperar listas de acciones...
            List<AccionesProgramadasPRDTO> listaOff = recuperarAcciones(TipoAccionProgramada.EMAGINA_PLANTILLA_REDUCIDA, true);
            List<AccionesProgramadasPRDTO> listaOn = recuperarAcciones(TipoAccionProgramada.EMAGINA_PLANTILLA_CONTRATADA, true);
            Map<String, AccionesProgramadasPRDTO> mapOn = mapearAccionesPorONT(listaOn);

            // inicializamos el proceso
            FinesSemanaEmaginaProcess process = new FinesSemanaEmaginaProcess(paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_URL),
                    paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_TOKEN),
                    !StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_SHARE)),
                    paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_PERFIL));
            process.mailSender(clienteMailBusiness.externalMail())
                    .mailTo(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_MAIL_ERROR_FINSEMANA));

            ObjectMapper omap = new ObjectMapper();
            omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            // 1 Desactiviacion
            if (listaOff != null && !listaOff.isEmpty()) {
                AccionesProgramadasPRDTO accionOn = null;
                List<AbonadoServicioCCDTO> listaServicios = null;
                for (AccionesProgramadasPRDTO item : listaOff) {
                    try {
                        dispositivoContratacionDiaria = omap.readValue(item.getTxtRequest(), ContratacionDiaria.class);
                        if (mapOn != null && mapOn.containsKey(dispositivoContratacionDiaria.getSerial())) {
                            // si tiene un on no es necesario realizar accion alguna.
                            cargoContratacion.setCodAbonado(dispositivoContratacionDiaria.getCodAbonado());
                            cargoContratacion.setCodCliente(dispositivoContratacionDiaria.getCodCliente());
                            aplicarCargo(cargoContratacion);
                            accionOn = mapOn.get(dispositivoContratacionDiaria.getSerial());
                            accionOn.setIndError(0);
                            accionesProgramadasPRBusiness.modify(accionOn);
                            listaOn.remove(accionOn);
                        } else {
                            listaServicios = abonadoServicioCCBusiness
                                    .findBasic(new AbonadoServicioCCDTO(new AbonadosCCDTO(dispositivoContratacionDiaria.getCodAbonado()))
                                            .addService(new ServiciosMKDTO(codServicioNoNat, "")));
                            if (listaServicios == null || listaServicios.isEmpty())
                                felixTemplate = felixTemplateNat;
                            else
                                felixTemplate = felixTemplateNoNat;

                            process.add(new ConfigDevice(dispositivoContratacionDiaria.getCodCliente(), dispositivoContratacionDiaria.getCodAbonado(),
                                    StringUtils.trim(dispositivoContratacionDiaria.getSerial()), felixTemplate));
                        }

                        item.setIndError(0);

                        accionesProgramadasPRBusiness.modify(item);

                    } catch (Exception ex) {
                        item.setIndError(1);
                        item.setTxtResponse(ex.getMessage());
                        if (dispositivoContratacionDiaria == null)
                            errores.add(item.getTxtRequest() + " Error: " + ex.getMessage());
                        else {
                            errores.add(new StringBuilder("[cliente: ").append(dispositivoContratacionDiaria.getCodCliente()).append(", abonado: ")
                                    .append(dispositivoContratacionDiaria.getCodAbonado()).append(", serial: ")
                                    .append(dispositivoContratacionDiaria.getSerial()).append("]").toString());
                        }
                        logger.error(ex.getMessage(), ex);
                        try {
                            accionesProgramadasPRBusiness.modify(item);
                        } catch (BusinessException | RuleException | ApiException e) {
                            logger.error(e.getMessage(), e);
                            errores.add(item.getTxtRequest() + " Error: Problema al actualizar acción programada.");
                        }
                    }
                }
            }
            listaOff = null;
            mapOn = null;

            // 2 Activación ---
            if (listaOn != null && !listaOn.isEmpty()) {

                Map<Long, String> cacheTemplate = new HashMap<>();
                ServicioProvisionMKDTO fprov = new ServicioProvisionMKDTO();
                fprov.setProvision(new SistemasProvisionPRDTO(new Long(AbonadoCodProvision.FELIX.value())));
                fprov.setFiltroPaquetes(Arrays
                        .stream(UtilsEnum.instance.tokenizer(paramGSBusiness.obtenerValor(FinalParamGSEnum.PAQUETES_FINES_DE_SEMANA))).map(s -> {
                            try {
                                return Long.parseLong(s);
                            } catch (Exception ex) {
                                return null;
                            }
                        }).filter(p -> p != null).collect(Collectors.toList()));
                fprov.setTipo(Constantes.Provision.TIPO_DATOS);
                List<ServicioProvisionMKDTO> elist = servicioProvisionMKBusiness.findByPaquetes(fprov);
                if (elist != null && !elist.isEmpty()) {
                    cacheTemplate = elist.parallelStream().collect(Collectors.toMap(k -> k.getServicio().getId(), v -> v.getTemplate()));
                } else {
                    throw new BusinessException("No hay plantillas definidas", "Falta configuración");
                }
                AbonadosCCDTO ab = null;

                // activaciones.
                for (AccionesProgramadasPRDTO item : listaOn) {
                    try {

                        // recuperamos la información
                        dispositivoContratacionDiaria = omap.readValue(item.getTxtRequest(), ContratacionDiaria.class);
                        cargoContratacion.setCodAbonado(dispositivoContratacionDiaria.getCodAbonado());
                        cargoContratacion.setCodCliente(dispositivoContratacionDiaria.getCodCliente());

                        // cargar la plantilla de felix correspondiente al servicio
                        ab = new AbonadosCCDTO();
                        ab.setFpaquetes(fprov.getFiltroPaquetes());
                        ab.setCodProvision(AbonadoCodProvision.FELIX.value());
                        ab.setVigente(Boolean.TRUE);
                        ab.setId(dispositivoContratacionDiaria.getCodAbonado());
                        List<AbonadosCCDTO> abList = abonadosCCBusiness.findBasic(ab);
                        if (abList != null && !abList.isEmpty()) {
                            ab = abList.get(0);
                            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
                            ps.setId(ab.getId());
                            ps.setPaquete(ab.getPaquete());
                            List<PaqueteServicioMKDTO> serviciosAbonado = paqueteServicioMKBusiness.findByAbonadoPackages(ps);
                            if (serviciosAbonado != null && !serviciosAbonado.isEmpty()) {
                                for (PaqueteServicioMKDTO servicio : serviciosAbonado) {
                                    if (cacheTemplate.containsKey(servicio.getServicio().getId())) {
                                        felixTemplate = cacheTemplate.get(servicio.getServicio().getId());
                                        break;
                                    }
                                }
                            }

                        }

                        // cargos extras
                        aplicarCargo(cargoContratacion);

                        // anotamos el abonado para lanzar la accion
                        process.add(new ConfigDevice(dispositivoContratacionDiaria.getCodCliente(), dispositivoContratacionDiaria.getCodAbonado(),
                                StringUtils.trim(dispositivoContratacionDiaria.getSerial()), felixTemplate));

                        item.setIndError(0);
                        accionesProgramadasPRBusiness.modify(item);

                    } catch (Exception ex) {
                        item.setIndError(1);
                        item.setTxtResponse(ex.getMessage());
                        if (dispositivoContratacionDiaria == null)
                            errores.add(item.getTxtRequest() + " Error: " + ex.getMessage());
                        else {
                            errores.add(new StringBuilder("[cliente: ").append(dispositivoContratacionDiaria.getCodCliente()).append(", abonado: ")
                                    .append(dispositivoContratacionDiaria.getCodAbonado()).append(", serial: ")
                                    .append(dispositivoContratacionDiaria.getSerial()).append("]").toString());
                        }
                        logger.error(ex.getMessage(), ex);
                        try {
                            accionesProgramadasPRBusiness.modify(item);
                        } catch (BusinessException | RuleException | ApiException e) {
                            logger.error(e.getMessage(), e);
                            errores.add(item.getTxtRequest() + " Error: No se puede actualizar acción programada.");
                        }
                    }
                }

            }

            new Thread(process).start();

        } catch (BusinessException | RuleException ex) {
            logger.error(ex.getMessage(), ex);
            errores.add("Error al inciar el proceso: " + ex.getMessage());
        }

        if (errores != null && !errores.isEmpty()) {
            MailDTO mdto = new MailDTO();

            mdto.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_MAIL_ERROR_FINSEMANA))));
            mdto.setSubject("Errores Fines de Semana");
            mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_EMPTY);

            Map<String, Object> params = new HashMap<>();
            StringBuilder sbuild = new StringBuilder();
            errores.stream().forEach(item -> sbuild.append(item).append("<br />"));
            params.put("body", sbuild.toString());
            try {
                clienteMailBusiness.sendMail(mdto, params);
            } catch (MailGosException mge) {
                logger.error(mge.getMessage(), mge);
            }
        }

    }

    private void aplicarCargo(CargosBIDTO cargo) throws BusinessException, RuleException, ApiException {
        CargosBIDTO item = new CargosBIDTO();
        item.setPeriodo(cargo.getPeriodo());
        item.setCodCliente(cargo.getCodCliente());
        item.setCodAbonado(item.getCodAbonado());
        item.setPeriodo(cargo.getPeriodo()); // Recuperar el periodo correcto.
        item.setConcepto(cargo.getConcepto());
        item.setNumCargo(1l);
        item.setImpCargo(cargo.getImpCargo());
        item.setIndDebe(1);
        item.setCodModulo(1l);
        item.setFecCargos(new Date());
        item.setNumUnidades(1d);
        item.setNumFactinterno(0l); // Si facturado numero interno de la factura, sino pues un 0
        item.setIndFacturable(1);

        ClientesBIDTO biCli = null;
        List<ClientesBIDTO> list = clientesBIBusiness
                .findBasic(new ClientesBIDTO(cargo.getCodCliente()).setCodPeriodoObject(cargo.getPeriodo().getId()));
        if (list != null && !list.isEmpty()) {
            biCli = list.get(0);
        }
        if (biCli != null && biCli.getIndFacturado() != null && biCli.getIndFacturado().longValue() > 0) {
            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(cargo.getPeriodo().getFecHasta());
            gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
            PeriodosBIDTO filtro = new PeriodosBIDTO();
            filtro.setFecDesde(gc.getTime());
            filtro.setCodCiclo(Constantes.CICLO.MENSUAL);
            List<PeriodosBIDTO> plist = periodosBIBusiness.obtenerPeriodoMes(filtro);
            if (plist != null && !plist.isEmpty()) {
                filtro = plist.get(0);
                item.setPeriodo(filtro);
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        "No se puede realizar la contratación por que hay periodo para el cargo");
            }
        }
        cargosBIBusiness.create(item);

    }

    private List<AccionesProgramadasPRDTO> recuperarAcciones(TipoAccionProgramada tipoAccion, boolean filtroNoEjecutada)
            throws BusinessException, RuleException, ApiException {
        AccionesProgramadasPRDTO filtro = new AccionesProgramadasPRDTO();
        filtro.setCodProvision(AbonadoCodProvision.FELIX.value());
        filtro.setFecEjecucion(UtilsEnum.instance.limpiarFecha(new Date()));
        filtro.setIndAccion(tipoAccion.getId());
        if (filtroNoEjecutada)
            filtro.setFiltrarNoEjecutada(filtroNoEjecutada);
        return accionesProgramadasPRBusiness.find(filtro);
    }

    private Map<String, AccionesProgramadasPRDTO> mapearAccionesPorONT(List<AccionesProgramadasPRDTO> list) throws BusinessException, RuleException {
        if (list != null && !list.isEmpty()) {
            ObjectMapper omap = new ObjectMapper();
            omap.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            return list.stream().collect(Collectors.toMap(k -> {
                try {
                    Map<String, Object> mapJson = omap.readValue(k.getTxtRequest(), new TypeReference<Map<String, Object>>() {
                    });
                    return (String) mapJson.get("serial");
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                    return "-1";
                }
            }, v -> v));
        }
        return null;
    }

    @Override
    public void contratacionServicioDiario(InfoContratacion info) throws RuleException, BusinessException, ApiException {
        SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);

        if (info.getDias() != null && !info.getDias().isEmpty()) {
            Date hoy = UtilsEnum.instance.limpiarFecha(new Date());

            Map<String, AccionesProgramadasPRDTO> map = null;

            AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
            accion.setCodProvision(AbonadoCodProvision.FELIX.value());
            accion.setFiltrarNoEjecutada(true);
            accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_CONTRATADA.getId());
            accion.setFiltrarMayorfecEjecucion(hoy);
            accion.setTxtRequest(new StringBuilder().append("%codCliente\":").append(info.getContrato().getCodCliente()).append("%codAbonado\":")
                    .append(info.getContrato().getCodAbonado()).toString());
            List<AccionesProgramadasPRDTO> list = accionesProgramadasPRBusiness.find(accion);
            if (list != null && list.isEmpty()) {
                map = list.stream().collect(Collectors.toMap(k -> sdf.format(k.getFecEjecucion()), v -> v));
            }
            ObjectMapper omap = new ObjectMapper();
            omap.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
            try {
                for (Date d : info.getDias()) {
                    if (map == null || !map.containsKey(sdf.format(d))) {
                        if (UtilsEnum.instance.limpiarFecha(d).equals(hoy)) {

                            accion = new AccionesProgramadasPRDTO();
                            accion.setCodProvision(AbonadoCodProvision.FELIX.value());
                            accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_CONTRATADA.getId());
                            accion.setFecEjecucion(hoy);
                            accion.setFecIntro(hoy);
                            accion.setTxtRequest(omap.writeValueAsString(info.getContrato()));
                            accion.setIndError(0);
                            accionesProgramadasPRBusiness.create(accion);

                            accion = new AccionesProgramadasPRDTO();
                            accion.setCodProvision(AbonadoCodProvision.FELIX.value());
                            accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_REDUCIDA.getId());
                            GregorianCalendar gc = new GregorianCalendar();
                            gc.setTime(d);
                            gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                            accion.setFecEjecucion(UtilsEnum.instance.limpiarFecha(gc.getTime()));
                            accion.setTxtRequest(omap.writeValueAsString(info.getContrato()));
                            accionesProgramadasPRBusiness.create(accion);

                            // Recuperar plantilla felix a aplicar
                            String felixTemplate = null;

                            Map<Long, String> cacheTemplate = new HashMap<>();
                            ServicioProvisionMKDTO fprov = new ServicioProvisionMKDTO();
                            fprov.setProvision(new SistemasProvisionPRDTO(new Long(AbonadoCodProvision.FELIX.value())));
                            fprov.setFiltroPaquetes(Arrays
                                    .stream(UtilsEnum.instance.tokenizer(paramGSBusiness.obtenerValor(FinalParamGSEnum.PAQUETES_FINES_DE_SEMANA)))
                                    .map(s -> {
                                        try {
                                            return Long.parseLong(s);
                                        } catch (Exception ex) {
                                            return null;
                                        }
                                    }).filter(p -> p != null).collect(Collectors.toList()));
                            fprov.setTipo(Constantes.Provision.TIPO_DATOS);
                            List<ServicioProvisionMKDTO> elist = servicioProvisionMKBusiness.findByPaquetes(fprov);
                            if (elist != null && !elist.isEmpty()) {
                                cacheTemplate = elist.stream().collect(Collectors.toMap(k -> k.getServicio().getId(), v -> v.getTemplate()));
                            } else {
                                throw new BusinessException("No hay plantillas definidas", "Falta configuración");
                            }

                            AbonadosCCDTO ab = new AbonadosCCDTO();
                            ab.setFpaquetes(fprov.getFiltroPaquetes());
                            ab.setCodProvision(AbonadoCodProvision.FELIX.value());
                            ab.setVigente(Boolean.TRUE);
                            ab.setId(info.getContrato().getCodAbonado());

                            List<AbonadosCCDTO> abList = abonadosCCBusiness.findBasic(ab);
                            if (abList != null && !abList.isEmpty()) {
                                ab = abList.get(0);
                                PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO();
                                ps.setId(ab.getId());
                                ps.setPaquete(ab.getPaquete());
                                List<PaqueteServicioMKDTO> serviciosAbonado = paqueteServicioMKBusiness.findByAbonadoPackages(ps);
                                if (serviciosAbonado != null && !serviciosAbonado.isEmpty()) {
                                    for (PaqueteServicioMKDTO servItem : serviciosAbonado) {
                                        if (cacheTemplate.containsKey(servItem.getServicio().getId())) {
                                            felixTemplate = cacheTemplate.get(servItem.getServicio().getId());
                                            break;
                                        }
                                    }
                                }

                                if (!StringUtils.isBlank(felixTemplate)) {
                                    // preparamos el cargo extra.
                                    Double importeServicio = Double
                                            .parseDouble(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_CONTRATACION_DIARIA_IMPORTE));
                                    Long conceptoCargo = Long
                                            .parseLong(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_CONTRATACION_DIARIA_CONCEPTO));

                                    // recuperamos periodo ??? o de forma individual?
                                    List<PeriodosBIDTO> listPeriodos = periodosBIBusiness
                                            .obtenerPeriodoActualCiclo(new PeriodosBIDTO().setCodCicloObject(Constantes.CICLO.MENSUAL));
                                    if (listPeriodos == null || listPeriodos.isEmpty()) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se encuentra periodo!");
                                    }

                                    CargosBIDTO cargoContratacion = new CargosBIDTO();
                                    cargoContratacion.setConcepto(new ConceptosBIDTO(conceptoCargo));
                                    cargoContratacion.setPeriodo(listPeriodos.get(0));
                                    listPeriodos = null;
                                    cargoContratacion.setImpCargo(importeServicio);
                                    cargoContratacion.setCodAbonado(info.getContrato().getCodAbonado());
                                    cargoContratacion.setCodCliente(info.getContrato().getCodCliente());
                                    conceptoCargo = null;
                                    importeServicio = null;
                                    aplicarCargo(cargoContratacion);

                                    // !!!!!!!!!!!!!!!!!!!!!!!!!!! TODO ACtivar provision en felix n
                                    new FinesSemanaEmaginaProcess(paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_URL),
                                            paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_TOKEN),
                                            !StringUtils.isBlank(paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_SHARE)),
                                            paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_FELIX_PERFIL))
                                                    .add(new ConfigDevice(info.getContrato().getCodCliente(), info.getContrato().getCodAbonado(),
                                                            info.getContrato().getSerial(), felixTemplate))
                                                    .run();
                                } else {
                                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se encuentra la plantilla de felix");
                                }
                            }
                        } else {
                            if (d.after(hoy)) {
                                accion = new AccionesProgramadasPRDTO();
                                accion.setCodProvision(AbonadoCodProvision.FELIX.value());
                                accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_CONTRATADA.getId());
                                accion.setFecIntro(new Date());
                                accion.setFecEjecucion(d);
                                accion.setTxtRequest(omap.writeValueAsString(info.getContrato()));
                                accionesProgramadasPRBusiness.create(accion);

                                accion = new AccionesProgramadasPRDTO();
                                accion.setCodProvision(AbonadoCodProvision.FELIX.value());
                                accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_REDUCIDA.getId());
                                GregorianCalendar gc = new GregorianCalendar();
                                gc.setTime(d);
                                gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                                accion.setFecIntro(new Date());
                                accion.setFecEjecucion(UtilsEnum.instance.limpiarFecha(gc.getTime()));
                                accion.setTxtRequest(omap.writeValueAsString(info.getContrato()));
                                accionesProgramadasPRBusiness.create(accion);
                            }
                        }
                    }
                }
            } catch (JsonProcessingException jpe) {
                throw new BusinessException(jpe.getMessage(), jpe);
            }
        }
    }

    @Override
    public void anularDiasContratados(InfoContratacion info) throws RuleException, BusinessException, ApiException {
        // comprobar para los dias contratos si el
        if (info.getDias() == null || info.getDias().isEmpty())
            return;

        if (info.getContrato() == null || info.getContrato().getCodCliente() == null || info.getContrato().getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        SimpleDateFormat sdf = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);

        Map<String, AccionesProgramadasPRDTO> map = null;

        List<AccionesProgramadasPRDTO> toDel = new ArrayList<>(info.getDias().size() * 2);

        Date hoy = UtilsEnum.instance.limpiarFecha(new Date());
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(hoy);
        gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
        Date mnyna = gc.getTime();
        AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
        accion.setCodProvision(AbonadoCodProvision.FELIX.value());
        accion.setFiltrarNoEjecutada(true);
        accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_CONTRATADA.getId());
        accion.setFiltrarMayorfecEjecucion(mnyna);
        accion.setTxtRequest(new StringBuilder().append("%codCliente\":").append(info.getContrato().getCodCliente()).append(",%codAbonado\":")
                .append(info.getContrato().getCodAbonado()).append("%").toString());
        List<AccionesProgramadasPRDTO> list = accionesProgramadasPRBusiness.find(accion);
        if (list != null && !list.isEmpty()) {
            map = list.stream().collect(Collectors.toMap(k -> sdf.format(k.getFecEjecucion()), v -> v));
        }
        list = null;

        if (map != null && !map.isEmpty()) {
            for (Date d : info.getDias()) {
                if (!UtilsEnum.instance.equalsObject(hoy, d) && d.after(hoy)) {
                    accion = map.get(sdf.format(d));
                    if (accion != null) {
                        toDel.add(accion);

                        // borramos la operacion off
                        accion = new AccionesProgramadasPRDTO();
                        accion.setCodProvision(AbonadoCodProvision.FELIX.value());
                        accion.setFiltrarNoEjecutada(true);
                        accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_REDUCIDA.getId());
                        gc.setTime(d);
                        gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
                        accion.setFecEjecucion(UtilsEnum.instance.limpiarFecha(gc.getTime()));
                        accion.setTxtRequest(new StringBuilder().append("%codCliente\":").append(info.getContrato().getCodCliente())
                                .append(",%codAbonado\":").append(info.getContrato().getCodAbonado()).append("%").toString());
                        list = accionesProgramadasPRBusiness.find(accion);
                        if (list != null && !list.isEmpty())
                            toDel.addAll(list);
                        list = null;
                        accion = null;
                    }
                }
            }
        }

        if (!toDel.isEmpty()) {
            for (AccionesProgramadasPRDTO a : toDel)
                accionesProgramadasPRBusiness.delete(a);
        }

    }

    @Override
    public List<InfoContratacion> recuperarInformacionPaquete(ClienteCCDTO cliente) throws RuleException, BusinessException, ApiException {
        /*
         * Devuelve el precio de la activación diaría junto con el total de días activos y el limite máximo a partir del cual sería gratuito.
         */
        List<InfoContratacion> list = null;

        Double importe = Double.parseDouble(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_CONTRATACION_DIARIA_IMPORTE));
        final Long conceptoCargo = Long.parseLong(paramGSBusiness.obtenerValor(FinalParamGSEnum.EMAGINA_CONTRATACION_DIARIA_CONCEPTO));

        Double impuesto = conceptosBIBusiness.obtenerImpuesto(new ConceptosBIDTO(conceptoCargo), clienteCCBusiness.obtenerCategoriaImpostiva(cliente),
                clienteCCBusiness.obtenerZonaImpostiva(cliente));
        if (impuesto != null) {
            importe += importe * (impuesto / 100);
            importe = (double) Math.round(importe * 100) / 100;
        }

        final List<Long> pfindesemana = Arrays
                .stream(UtilsEnum.instance.tokenizer(paramGSBusiness.obtenerValor(FinalParamGSEnum.PAQUETES_FINES_DE_SEMANA))).map(s -> {
                    try {
                        return Long.parseLong(s);
                    } catch (Exception ex) {
                        return null;
                    }
                }).filter(p -> p != null).collect(Collectors.toList());

        final List<Long> ontFelix = Arrays.stream(UtilsEnum.instance.tokenizer(paramGSBusiness.obtenerValor(FinalParamGSEnum.ALEA_ONT))).map(ont -> {
            try {
                return Long.parseLong(ont);
            } catch (Exception ex) {
                return null;
            }
        }).filter(ont -> ont != null).collect(Collectors.toList());

        if (pfindesemana != null && pfindesemana.size() > 0 && ontFelix != null && !ontFelix.isEmpty()) {

            final Date hoy = UtilsEnum.instance.limpiarFecha(new Date());
            GregorianCalendar gc = new GregorianCalendar();
            gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
            final Date incioMes = gc.getTime();
            gc = null;

            AbonadosCCDTO filtro = new AbonadosCCDTO();
            filtro.setFpaquetes(pfindesemana);
            filtro.setCodProvision(AbonadoCodProvision.FELIX.value());
            filtro.setVigente(Boolean.TRUE);
            filtro.setCliente(cliente);

            List<AbonadosCCDTO> listAbonado = abonadosCCBusiness.findBasic(filtro);
            if (listAbonado != null && !listAbonado.isEmpty()) {

                List<AbonadoArticuloCCDTO> onts = null;
                AbonadoArticuloCCDTO dispositivo = null;
                list = new ArrayList<>();
                InfoContratacion contrato = null;

                AbonadoArticuloCCDTO articulo = new AbonadoArticuloCCDTO();
                articulo.setArticulosAFiltrar(ontFelix);

                for (AbonadosCCDTO ab : listAbonado) {

                    // 2.1 recuperamos el numserie/ref ont
                    articulo.setAbonado(ab);
                    onts = abonadoArticuloCCBusiness.obtenerArticulosInstalados(articulo);
                    if (onts != null && !onts.isEmpty()) {
                        dispositivo = onts.get(0);
                        contrato = new InfoContratacion();
                        contrato.setImporteDiario(importe);
                        contrato.setName(ab.getTxtTerminal());
                        contrato.setContrato(new ContratacionDiaria());
                        contrato.getContrato().setCodAbonado(ab.getId());
                        contrato.getContrato().setCodCliente(cliente.getId());
                        contrato.setDias(new ArrayList<>());
                        contrato.getContrato().setSerial(dispositivo.getRefArticulo());
                        list.add(contrato);
                        // dudas, apuntar todo las operaciones y lanzar despues en a feliex en otoro hilo.
                        // liberamos conexiones.

                        AccionesProgramadasPRDTO accion = new AccionesProgramadasPRDTO();
                        accion.setCodProvision(AbonadoCodProvision.FELIX.value());
                        // accion.setFiltrarNoEjecutada(true);
                        accion.setIndAccion(TipoAccionProgramada.EMAGINA_PLANTILLA_CONTRATADA.getId());
                        accion.setFiltrarMayorfecEjecucion(incioMes);
                        accion.setTxtRequest(new StringBuilder().append("%codCliente\":").append(contrato.getContrato().getCodCliente())
                                .append(",%codAbonado\":").append(contrato.getContrato().getCodAbonado()).append("%").toString());
                        List<AccionesProgramadasPRDTO> listAcciones = accionesProgramadasPRBusiness.find(accion);
                        if (listAcciones != null && !listAcciones.isEmpty()) {
                            for (AccionesProgramadasPRDTO a : listAcciones) {
                                contrato.getDias().add(a.getFecEjecucion());
                            }
                        }

                        calcularDiasDisponibles(contrato, hoy);
                    }

                }
            }
        }

        return list;
    }

    private void calcularDiasDisponibles(InfoContratacion contrato, final Date hoy) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(hoy);
        gc.add(GregorianCalendar.DAY_OF_YEAR, 31);
        Date maxDate = gc.getTime();
        gc.setTime(hoy);
        Date nextDay = gc.getTime();
        contrato.setDiasDisponibles(new ArrayList<>(30));

        Comparator<Date> comparadorFechas = (o1, o2) -> UtilsEnum.instance.compararFechas(o1, o2);
        Collections.sort(contrato.getDias(), comparadorFechas);

        while (nextDay.before(maxDate)) {
            if (Collections.binarySearch(contrato.getDias(), nextDay, comparadorFechas) < 0) {
                contrato.getDiasDisponibles().add(nextDay);
            }
            gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
            nextDay = gc.getTime();
        }

    }
}
