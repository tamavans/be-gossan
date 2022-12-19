package es.gossan.be.clients.emagina.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IFacturaBIBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.be.app.sp.data.business.INotificacionesSPBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.it.sage.ISageBusiness;
import es.gossan.be.system.communication.mail.business.ClienteMailBusiness;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.be.system.communication.sms.business.ISMSFacade;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.almacen.EstadosSPEnum;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.sage.GSException;
import es.gossan.sage.dto.ImpagoDTO;

@Component("emaginaImpagadoBusiness")
@RequestScope
// Se quita las transacciones sage queda fuera de la transacción, pensar un sistema de transacción por operación que deshaga el cambio en SAGE.
// @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EmaginaImpagadoBusiness implements IEmaginaImpagadoBusiness {

    private static final Logger logger = Logger.getLogger(EmaginaImpagadoBusiness.class);

    @Autowired(required = true)
    private IUtilsMessages utilsMessages;
    @Autowired
    private IParamGSBusiness paramGSBusiness = null;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness = null;
    @Autowired
    private IFacturaBIBusiness facturaBIBusiness = null;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness = null;
    @Autowired
    private ISMSFacade smsFacade = null;
    @Autowired
    private IClienteMailBusiness clienteMailBusiness = null;
    @Autowired
    private INotificacionesSPBusiness notificacionesSPBusiness = null;
    @Autowired
    private ISageBusiness sageBusiness;

    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    private String notificacionError = null;

    public void gestionarImpagados() {

        List<Long> formasPago = null;
        List<String> errores = new ArrayList<String>();

        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_MAIL_NOTIF_ERROR);
            notificacionError = (param != null && !StringUtils.isBlank(param.getValor())) ? param.getValor() : null;
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_FILTRAR_FORMA_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                formasPago = new ArrayList<>();
                for (String s : StringUtils.split(param.getValor(), ",")) {
                    try {
                        formasPago.add(Long.parseLong(StringUtils.trim(s)));
                    } catch (Exception ex) {
                        logger.error("no es un id forma pago" + s);
                    }
                }
            }
            param = null;
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            notificacionError = null;
        }

        sincronizarSage();

        logger.info("[GESTION INCIDENCIAS]: inicio");
        // proceso de impago de una factura
        avanzarIncidencia(Constantes.TrabajosImpagos.AVISO_IMPAGO, Constantes.TrabajosImpagos.AVISO_SUSPENSION, Constantes.TiposImpagos.IMPAGO, 15,
                true, formasPago, errores);
        avanzarIncidencia(Constantes.TrabajosImpagos.AVISO_SUSPENSION, Constantes.TrabajosImpagos.SUSPENSION, Constantes.TiposImpagos.IMPAGO, 30,
                false, formasPago, errores);
        avanzarIncidencia(Constantes.TrabajosImpagos.SUSPENSION, Constantes.TrabajosImpagos.AVISO_CORTE, Constantes.TiposImpagos.IMPAGO, 75, true,
                formasPago, errores);
        avanzarIncidencia(Constantes.TrabajosImpagos.AVISO_CORTE, Constantes.TrabajosImpagos.CORTE, Constantes.TiposImpagos.IMPAGO, 90, false,
                formasPago, errores);

        // proceso de impago de más de una factura el mismo año
        avanzarIncidencia(Constantes.TrabajosImpagos.AVISO_IMPAGO, Constantes.TrabajosImpagos.AVISO_CORTE, Constantes.TiposImpagos.IMPAGO_RECUERRENTE,
                15, true, formasPago, errores);
        avanzarIncidencia(Constantes.TrabajosImpagos.AVISO_CORTE, Constantes.TrabajosImpagos.CORTE, Constantes.TiposImpagos.IMPAGO_RECUERRENTE, 30,
                false, formasPago, errores);

        logger.info("[GESTION INCIDENCIAS]: fin");
        if (!errores.isEmpty()) {
            notificarCorreoError(errores);
        }
    }

    public void gestionarImpagadosNoSage() {

        ParamGSDTO param = null;
        notificacionError = null;
        List<String> errores = new ArrayList<>();
        Set<String> impagosNumRefList = null;

        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_MAIL_NOTIF_ERROR);
            notificacionError = (param != null && !StringUtils.isBlank(param.getValor())) ? param.getValor() : null;

            impagosNumRefList = sageBusiness.obtenerImpagosNew();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            if (impagosNumRefList == null) {
                errores.add("Error de conexion con SAGE");
            }
        }

        logger.info("[GESTION DESHACER COBROS]: inicio");

        if (impagosNumRefList != null) {
            Set<String> enCartera = new HashSet<>();
            try {

                FacturaBIDTO filtro = new FacturaBIDTO();
                filtro.setIndPacobros(1);
                List<FacturaBIDTO> cobros = facturaBIBusiness.find(filtro);

                for (FacturaBIDTO factura : cobros) {

                    if (!impagosNumRefList.contains(factura.getNumFactura())) {
                        logger.info(factura.getNumFactura());
                        try {
                            facturaBIBusiness.deshacerPasoACobro(factura, false);
                        } catch (Exception e) {

                            // Se captura la excepcion para analizar casos de cancelacion manual sin afectar a la ejecucion completa
                            errores.add("[GESTION DESHACER COBROS]: ".concat(factura.getNumFactura()));
                            logger.error(factura.getNumFactura());
                            logger.error(e.getMessage(), e);
                            if (e.getCause() instanceof GSException) {
                                GSException g = (GSException) e.getCause();
                                if (g.getErrores() != null && !g.getErrores().isEmpty()) {
                                    for (String msg : g.getErrores())
                                        logger.error(msg);
                                }

                            }
                        }
                    } else {
                        enCartera.add(factura.getNumFactura());
                    }
                }

                logger.info("[GESTION PASO A COBROS]: inicio");
                for (String impagoNumRef : impagosNumRefList) {
                    FacturaBIDTO dto = new FacturaBIDTO();
                    dto.setNumFactura(impagoNumRef);

                    List<FacturaBIDTO> facturaList = facturaBIBusiness.find(dto);
                    if (facturaList != null && !facturaList.isEmpty() && !enCartera.contains(facturaList.get(0).getNumFactura())) {
                        logger.info(facturaList.get(0).getNumFactura());
                        facturaBIBusiness.pasoACobros(facturaList.get(0));
                    }
                }

            } catch (Exception e) {
                errores.add(e.getMessage());
                logger.error(e.getMessage(), e);
                logger.error("#### [IMPAGADOS]: Se han producido errores");
                if (e.getCause() instanceof GSException) {
                    GSException g = (GSException) e.getCause();
                    if (g.getErrores() != null && !g.getErrores().isEmpty()) {
                        for (String msg : g.getErrores())
                            logger.error(msg);
                    }

                }

            }
        }
        logger.info("#### [SAGE]: proceso SAGE finalizado");
        logger.info("[GESTION INCIDENCIAS]: fin");
        if (!errores.isEmpty()) {
            notificarCorreoError(errores);
        }
    }

    private void avanzarIncidencia(long avisoImpago, long avisoSuspension, long impago, int dias, boolean notificar, List<Long> formasPago,
            List<String> errores) {

        List<IncidenciasPasosSPDTO> incidencias;
        IncidenciasPasosSPDTO incidencia;
        FacturaBIDTO factura;

        incidencia = new IncidenciasPasosSPDTO();
        incidencia.setTrabajo(new TrabajosSPDTO(avisoImpago));
        incidencia.setTipo(new TiposSPDTO(impago));
        incidencia.setEstado(new EstadosSPDTO(EstadosSPEnum.INICIAL.getValue()));

        try {

            incidencias = incidenciasPasosSPBusiness.find(incidencia);

            if (incidencias != null && !incidencias.isEmpty()) {

                for (IncidenciasPasosSPDTO incidenciaFor : incidencias) {
                    try {
                        if (incidenciaFor.getIncidencia().getFactura() != null && incidenciaFor.getIncidencia().getFactura().getId() != null) {

                            factura = facturaBIBusiness.findById(new FacturaBIDTO(incidenciaFor.getIncidencia().getFactura().getId()));

                            logger.info("[GESTION INCIDENCIAS]: Procesando Factura : " + factura.getNumFactura());

                            if ((((new Date()).getTime() - factura.getFecVencimiento().getTime()) / (24 * 60 * 60 * 1000)) >= dias) {

                                incidenciaFor.setTrabajo(new TrabajosSPDTO(avisoSuspension));

                                incidenciasPasosSPBusiness.anvanzarIncidenciaTrabajo(incidenciaFor);
                                try {
                                    incidenciaFor.getIncidencia().setFactura(factura);
                                    incidenciasPasosSPBusiness.lanzarNotificaciones(incidenciaFor);
                                } catch (Exception ex) {
                                    logger.error(ex.getMessage(), ex);
                                    errores.add(utilsMessages.getError(ex.getMessage()));
                                }
                                if (notificar && (formasPago == null || formasPago != null && formasPago.contains(factura.getIndFormapago()))) {
                                    notificarPorCertificado(incidenciaFor, factura,
                                            clienteCCBusiness.obtenerLocale(new ClienteCCDTO(factura.getCodCliente())));
                                    logger.info("[GESTION INCIDENCIAS]: Factura Notificada: " + factura.getNumFactura());
                                }
                            }
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        errores.add("Incidencia " + (incidenciaFor != null && incidenciaFor.getIncidencia() != null
                                ? String.valueOf(incidenciaFor.getIncidencia().getId())
                                : " ") + "; ERR: " + utilsMessages.getError(e.getMessage()));
                    } catch (RuleException e) {
                        logger.error(e.getMessage(), e);
                        errores.add("Incidencia " + (incidenciaFor != null && incidenciaFor.getIncidencia() != null
                                ? String.valueOf(incidenciaFor.getIncidencia().getId())
                                : " ") + "; ERR: " + e.getMessage());
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            errores.add(utilsMessages.getError(e.getMessage()));
        } catch (RuleException e) {
            logger.error(e.getMessage(), e);
            errores.add(e.getMessage());
        }
    }

    /*
     * generar el pdf del parte de trabajo según lo que tengamos configurado en sp_notificaciones para el estado de la incidenica. y lo envía por la
     * plantaforma de lleida.net.
     * 
     * @param i
     */
    private void notificarPorCertificado(IncidenciasPasosSPDTO i, FacturaBIDTO factura, String locale) throws BusinessException, RuleException {
        // i.getIncidencia().getCliente()
        i.getIncidencia().setCliente(clienteCCBusiness.findById(i.getIncidencia().getCliente()));
        List<String> mails = new ArrayList<String>();
        if (!StringUtils.isBlank(i.getIncidencia().getCliente().getTxtEmail())) {
            for (String em : StringUtils.split(StringUtils.replace(i.getIncidencia().getCliente().getTxtEmail(), ",", ";"), ";")) {
                em = StringUtils.trim(em);
                if (EmailValidator.instance.validarMail(em)) {
                    mails.add(em);
                }
            }
        }

        ParamGSDTO param = null;
        // DecimalFormat fdc = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);

        SimpleDateFormat ffecha = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);
        SimpleDateFormat fmesanio = new SimpleDateFormat(GosFormatter.Date.MYEAR_FORMAT);
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(new Date());
        gc.add(GregorianCalendar.DAY_OF_YEAR, 15);

        if (!mails.isEmpty()) {
            NotificacionesSPDTO notif = new NotificacionesSPDTO();
            notif.setTipo(i.getTipo());
            notif.setTrabajo(i.getTrabajo());
            notif.setEstado(i.getEstado());
            notif = notificacionesSPBusiness.obtenerNotificacion(notif);

            MailDTO mdto = new MailDTO();

            Map<String, String> map = new HashMap<String, String>();

            if (notif != null && !StringUtils.isBlank(notif.getAsunto())) {
                mdto.setSubject(notif.getAsunto());
            } else {
                param = paramGSBusiness.obtenerParametro(
                        FinalParamGSEnum.IMPAGO_NOTIF_MAIL_SUBJECT_TRABAJO.getKey() + String.valueOf(i.getTrabajo().getId()) + locale);
                mdto.setSubject(param.getValor());
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_TRABAJO.getKey() + String.valueOf(i.getTrabajo().getId()));
            mdto.setTemplate(StringUtils.replace(param.getValor(), ".vm", locale + ".vm"));

            mdto.setMails(mails);
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_ECERTIFICADO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                mdto.setBccmails(Arrays.asList(StringUtils.trim(param.getValor())));
            }

            map.put("subject", mdto.getSubject());
            map.put("mesanio", fmesanio.format(factura.getFecEmision())); // fec emision
            map.put("fechapago", ffecha.format(gc.getTime())); // fec vencimiento

            // CarteraCODTO co = new CarteraCODTO();
            // co.setCodCliente(i.getIncidencia().getCliente().getId());
            // map.put("ACUMDEUDA", fdc.format(carteraCOBusiness.obtenerImporteClienteCartera(co)));
            //
            // IntroCarteraCODTO intro = new IntroCarteraCODTO();
            // intro.setCodIncidencia(i.getIncidencia().getId());
            // List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
            // if (valorDeuda != null && !valorDeuda.isEmpty()) {
            // map.put("DEUDADEV", fdc.format(valorDeuda.get(0)));
            // }

            map.put("name", i.getIncidencia().getCliente().getName());

            AttachementDTO attach = null;
            attach = new AttachementDTO();

            param = paramGSBusiness
                    .obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FNAME_TRABAJO.getKey() + String.valueOf(i.getTrabajo().getId()) + locale);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                attach.setName(param.getValor());
            } else {
                attach.setName("Notificacion.pdf");
            }

            if (notif != null) {
                if (notif.getInforme() != null && !StringUtils.isBlank(notif.getInforme().getFichero())) {
                    attach.setData(incidenciasPasosSPBusiness.generarInforme(notif.getInforme().getFichero(), i.getIncidencia().getId()));
                } else {
                    attach = null;
                }
            } else {
                attach = null;
            }
            try {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FROM);
                if (param != null && !StringUtils.isBlank(param.getValor()) && EmailValidator.instance.validarMail(param.getValor())) {
                    clienteMailBusiness.sendMail(mdto, map, "", param.getValor(),
                            attach != null ? new AttachementDTO[] { attach } : new AttachementDTO[] {});
                    loggerMails(mdto);
                } else {
                    clienteMailBusiness.sendMail(mdto, map, attach != null ? new AttachementDTO[] { attach } : new AttachementDTO[] {});
                    loggerMails(mdto);
                }
            } catch (MailGosException mge) {
                logger.error(mge.getMessage(), mge);
            }

        } else {
            SMSDTO sms = new SMSDTO();
            sms.setCertificado(true);
            sms.setCliente(i.getIncidencia().getCliente().getName());
            sms.setDestinatario(i.getIncidencia().getCliente().getTxtNumtelf1());

            param = paramGSBusiness
                    .obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_SMS_TRABAJO.getKey() + String.valueOf(i.getTrabajo().getId()) + locale);
            sms.setMensaje(param.getValor());

            if (StringUtils.indexOf(sms.getMensaje(), "|mesanio|") >= 0) {
                sms.setMensaje(StringUtils.replace(sms.getMensaje(), "|mesanio|", fmesanio.format(factura.getFecEmision())));
            }

            if (StringUtils.indexOf(sms.getMensaje(), "|fechapago|") >= 0) {
                sms.setMensaje(StringUtils.replace(sms.getMensaje(), "|fechapago|", ffecha.format(gc.getTime())));
            }

            smsFacade.enviar(sms);
            logger.info(String.format("SMS Enviado [%s] Mensaje: [%s]", sms.getDestinatario(), sms.getMensaje()));
        }
    }

    private void loggerMails(MailDTO mdto) {
        StringBuilder sbuild = new StringBuilder("Correo Enviado : ");
        for (String m : mdto.getMails())
            sbuild.append(m).append(" ");
        if (mdto.getBccmails() != null) {
            sbuild.append(" - BC: ");
            for (String bcm : mdto.getBccmails())
                sbuild.append(bcm);
        }
        logger.info(sbuild.toString());
    }

    private void sincronizarSage() {

        try {
            logger.info("#### [SAGE] Comienza la sincronizacion ");
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INTEGRACION_SAGE_URL_SERVICE);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {

                List<AsignacionesSPDTO> tecnicos = new ArrayList<>();
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_AVISO_TECNICOS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    String[] tlist = param.getValor().split(",");
                    for (String tid : tlist) {
                        try {
                            tecnicos.add(new AsignacionesSPDTO(Long.parseLong(StringUtils.trim(tid))));
                        } catch (Exception e) {
                        }
                    }
                }

                logger.info("#### [SAGE]: obteniendo facturas ");
                List<ImpagoDTO> list = sageBusiness.obtenerImpagos();
                logger.info("#### [SAGE]: facturas recibidas " + String.valueOf((list != null ? list.size() : 0)));

                if (list != null && !list.isEmpty()) {
                    IncidenciasPasosSPDTO ipasos = new IncidenciasPasosSPDTO();
                    FacturaBIDTO factura = null;
                    List<FacturaBIDTO> lf = null;
                    IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.add(GregorianCalendar.MONTH, -12);
                    filtro.setFecIntroduccion(gc.getTime());
                    filtro.setIncidencia(new IncidenciasSPDTO());
                    filtro.getIncidencia().setCliente(new ClienteCCDTO());
                    filtro.setFiltrarTipos(Arrays.asList(Constantes.TiposImpagos.IMPAGO, Constantes.TiposImpagos.IMPAGO_RECUERRENTE));
                    Long total = null;
                    for (ImpagoDTO i : list) {
                        try {
                            ipasos = new IncidenciasPasosSPDTO();
                            ipasos.setIncidencia(new IncidenciasSPDTO(0l));
                            ipasos.getIncidencia().setCliente(new ClienteCCDTO(0l));

                            logger.info("#### [SAGE]: buscando factura - " + String.valueOf(i.getNumFactura()));
                            lf = facturaBIBusiness.find(new FacturaBIDTO().setNumFacturaObject(i.getNumFactura()));
                            if (lf != null && !lf.isEmpty()) {
                                factura = lf.get(0);

                                logger.info("#### [SAGE]: Encontrada");

                                if (!i.isCobro()) {
                                    logger.info("#### [SAGE - PAGO]: De Impago ");
                                    ipasos.setIncidencia(new IncidenciasSPDTO());
                                    ipasos.getIncidencia().setCliente(new ClienteCCDTO(factura.getCodCliente()));
                                    ipasos.getIncidencia().setFactura(factura);

                                    ipasos.setTxtDescripcion("");
                                    ipasos.setEstado(new EstadosSPDTO(EstadosSPEnum.INICIAL.getValue()));
                                    ipasos.setTrabajo(new TrabajosSPDTO(Constantes.TrabajosImpagos.AVISO_IMPAGO));
                                    ipasos.setPrioridad(new PrioridadesSPDTO(Constantes.Prioridaes.ALTA));
                                    filtro.getIncidencia().getCliente().setId(factura.getCodCliente());
                                    total = incidenciasPasosSPBusiness.incidenciasAbiertasImpagados(filtro);
                                    if (total != null && total > 0) {
                                        ipasos.setTipo(new TiposSPDTO(Constantes.TiposImpagos.IMPAGO_RECUERRENTE));
                                    } else {
                                        ipasos.setTipo(new TiposSPDTO(Constantes.TiposImpagos.IMPAGO));
                                    }
                                    total = null;

                                    ipasos.setAsignaciones(tecnicos);
                                    ipasos.setTxtAccion("Impagados");
                                    incidenciasPasosSPBusiness.create(ipasos);
                                    logger.info("#### [SAGE - IMPAGO]: Incidencia creada ");

                                    try {
                                        // actualización Sage.
                                        facturaBIBusiness.pasoACobros(factura);
                                        logger.info("#### [SAGE - IMPAGO]:  Paso a Cobros " + String.valueOf(factura.getId()));

                                        // notificada a SAGE.
                                        i.setNumIncidencia(String.valueOf(ipasos.getIncidencia().getId()));
                                        i.setEstado("2");
                                        sageBusiness.actualizarImpagos(i);
                                        logger.info("#### [SAGE - IMPAGO]:  Notificada a Sage " + String.valueOf(factura.getId()));

                                    } catch (BusinessException e) {
                                        incidenciasPasosSPBusiness.delete(ipasos);
                                        String error = e.getMessage();
                                        if (e.getCause() instanceof GSException) {
                                            GSException g = (GSException) e.getCause();
                                            error = g.getMessage();
                                            if (g.getErrores() != null)
                                                for (String msg : g.getErrores())
                                                    error += " <br /> " + msg;
                                        }
                                        notificarCorreoError(ipasos, i, error, "");
                                    }
                                } else {
                                    logger.info("#### [SAGE - PAGO]: De pago ");
                                    ipasos = new IncidenciasPasosSPDTO();
                                    ipasos.setIncidencia(new IncidenciasSPDTO());
                                    ipasos.getIncidencia().setFactura(factura);
                                    ipasos.getIncidencia().setCliente(new ClienteCCDTO(factura.getCodCliente()));
                                    ipasos.setFiltrarTipos(Arrays.asList(Constantes.TiposImpagos.IMPAGO, Constantes.TiposImpagos.IMPAGO_RECUERRENTE));
                                    List<IncidenciasPasosSPDTO> ilist = incidenciasPasosSPBusiness.find(ipasos);
                                    if (ilist != null && !ilist.isEmpty()) {
                                        ipasos = ilist.get(0);
                                        ipasos.getEstado().setId(EstadosSPEnum.FINAL.getValue());
                                        ipasos.setTxtAccion("Impagados");
                                        incidenciasPasosSPBusiness.modify(ipasos);
                                        logger.info("#### [SAGE - PAGO]: Incidencia cerrada ");
                                    } else {
                                        logger.info("#### [SAGE]: Incidencia relacionada con factura no encontrada. ");
                                        notificarCorreoError(null, i, "N/A", "Incidencia no encontrada: " + String.valueOf(factura.getId()));
                                    }

                                    try {
                                        facturaBIBusiness.deshacerPasoACobro(factura, false);

                                        logger.info("#### [SAGE - PAGO]: Deshace paso cobros ");
                                        if (ipasos != null && ipasos.getIncidencia() != null && ipasos.getIncidencia().getId() != null)
                                            i.setNumIncidencia(String.valueOf(ipasos.getIncidencia().getId()));
                                        else
                                            i.setNumIncidencia("");
                                        i.setEstado("7");
                                        sageBusiness.actualizarImpagos(i);
                                        logger.info("#### [SAGE - PAGO]: Notificado SAGE ");

                                    } catch (BusinessException e) {
                                        logger.error(e.getMessage(), e);
                                        if (ipasos != null && ipasos.getIncidencia() != null && ipasos.getIncidencia().getId() != null) {
                                            ipasos.getEstado().setId(EstadosSPEnum.INICIAL.getValue());
                                            ipasos.setTxtAccion("Impagados");
                                            incidenciasPasosSPBusiness.modify(ipasos);
                                        }
                                        // incidenciasPasosSPBusiness.delete(ipasos);
                                        // Enviar Mail de error igual tecnico de granollers.
                                        String error = e.getMessage();
                                        if (e.getCause() instanceof GSException) {
                                            GSException g = (GSException) e.getCause();
                                            error = g.getMessage();
                                            if (g.getErrores() != null)
                                                for (String msg : g.getErrores())
                                                    error += " <br /> " + msg;
                                        }
                                        notificarCorreoError(ipasos, i, error, "");
                                    }
                                }
                            } else {
                                logger.info("#### [SAGE]: No encontrada ");
                                notificarCorreoError(ipasos, i, "N/A", "Factura no encontrada: " + String.valueOf(i.getNumFactura()));
                            }

                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                            logger.error("#### [IMPAGADOS]: Se han producido errores");
                            if (e.getCause() instanceof GSException) {
                                GSException g = (GSException) e.getCause();
                                if (g.getErrores() != null && !g.getErrores().isEmpty()) {
                                    for (String msg : g.getErrores())
                                        logger.error(msg);
                                }

                            }

                            notificarCorreoError(ipasos, i, "N/A", "Error al procesar la factura : " + String.valueOf(i.getNumFactura()));
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            logger.error("#### [IMPAGADOS]: Se han producido errores");
            if (e.getCause() instanceof GSException) {
                GSException g = (GSException) e.getCause();
                if (g.getErrores() != null && !g.getErrores().isEmpty()) {
                    for (String msg : g.getErrores())
                        logger.error(msg);
                }

            }
        }
        logger.info("#### [SAGE]: proceso SAGE finalizado");
    }

    private void notificarCorreoError(List<String> errores) {
        if (notificacionError != null && errores != null && !errores.isEmpty()) {
            try {
                Map<String, String> map = new HashMap<String, String>();

                MailDTO mdto = new MailDTO();
                mdto.setSubject("Error [PROCESO IMPAGADOS] - Procesado de incidencias");
                mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_ERROR_PROCESO_IMPAGADO);

                mdto.setMails(Arrays.asList(notificacionError));

                map.put("subject", mdto.getSubject());
                map.put("cliente", "N/A");
                map.put("incidencia", "N/A");
                map.put("factura", "N/A");
                map.put("movimiento", "N/A");
                map.put("respuesta_sage", "N/A");

                StringBuilder sbuild = new StringBuilder();
                for (String err : errores) {
                    sbuild.append(err);
                }
                map.put("error", sbuild.toString());

                clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] {});
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    private void notificarCorreoError(IncidenciasPasosSPDTO inc, ImpagoDTO imp, String respuestaSage, String error) {
        if (notificacionError != null) {
            try {
                Map<String, String> map = new HashMap<String, String>();

                MailDTO mdto = new MailDTO();
                mdto.setSubject("Error [PROCESO IMPAGADOS]");
                mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_ERROR_PROCESO_IMPAGADO);

                mdto.setMails(Arrays.asList(notificacionError));

                map.put("subject", mdto.getSubject());
                if (inc != null && inc.getIncidencia() != null) {
                    map.put("cliente", String.valueOf(inc.getIncidencia().getCliente().getId()));
                    map.put("incidencia", String.valueOf(inc.getIncidencia().getId()));
                } else {
                    map.put("cliente", "N/A");
                    map.put("incidencia", "N/A");
                }
                map.put("factura", imp.getNumFactura());
                map.put("movimiento", imp.isCobro() ? "Pago" : "Impago");
                map.put("respuesta_sage", respuestaSage);
                map.put("error", error);

                clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] {});
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }
}
