package es.gossan.be.app.sp.controller;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.app.sp.incidencias.mapper.IncidenciasPasosSPMapper;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasSPDTO;
import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TiposSPDTO;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.formatters.GosFormatter;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.app.sp.data.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.kernel.app.sp.data.business.INotificacionesSPBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS)
public class ControllerSPIncidenciasPasos extends BasicController<IncidenciasPasosSPDTO, IncidenciasPasosSPMapper, IIncidenciasPasosSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPIncidenciasPasos.class);

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private IUtilsMessages utilsMessages;
    @Autowired
    private IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private INotificacionesSPBusiness notificacionesSPBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;
    @Autowired
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    @Autowired
    private IClienteMailBusiness clienteMailBusiness;
    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;

    @Override
    @Autowired
    public void setBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        super.setBusiness(incidenciasPasosSPBusiness);
    }

    @Override
    protected IncidenciasPasosSPDTO getObjectFor(Long id) {
        IncidenciasPasosSPDTO filter = new IncidenciasPasosSPDTO();
        filter.setIncidencia(new IncidenciasSPDTO(id));
        return filter;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @GetMapping(path = "/{id}")
    public IncidenciasPasosSPDTO obtenerPorID(@PathVariable Long id) {
        try {
            IncidenciasPasosSPDTO i = getBusiness().findById(new IncidenciasPasosSPDTO(id));
            recuperarDatosClienteAbonadoDireccion(i);

            return i;
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/{id}/{codSeq}")
    public IncidenciasPasosSPDTO obtenerPorID(@PathVariable Long id, @PathVariable Long codSeq) {
        try {
            IncidenciasPasosSPDTO ip = new IncidenciasPasosSPDTO(id);
            ip.setCodSeq(codSeq);
            ip = getBusiness().findById(ip);
            recuperarDatosClienteAbonadoDireccion(ip);
            return ip;
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    private void recuperarDatosClienteAbonadoDireccion(IncidenciasPasosSPDTO i) throws BusinessException, RuleException, ApiException {
        if (i != null && i.getIncidencia() != null && i.getIncidencia().getCliente() != null && i.getIncidencia().getCliente().getId() != null) {
            i.getIncidencia().setCliente(clienteCCBusiness.clienteBasicoPorID(i.getIncidencia().getCliente()));
            if (i.getIncidencia().getAbonado() != null && //
                    i.getIncidencia().getAbonado().getId() != null && //
                    i.getIncidencia().getAbonado().getId() > 0) {
                i.getIncidencia().setAbonado(abonadosCCBusiness.findById(i.getIncidencia().getAbonado()));
                i.getIncidencia().setDireccion(i.getIncidencia().getAbonado().getDireccion());
                i.getIncidencia().getAbonado().setDireccion(new DireccionCCDTO(i.getIncidencia().getAbonado().getDireccion().getId()));
            } else {
                DireccionClienteCCDTO dirCli = new DireccionClienteCCDTO();
                dirCli.setDireccion(new DireccionCCDTO());
                dirCli.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValue()));
                dirCli.setCliente(i.getIncidencia().getCliente());
                List<DireccionClienteCCDTO> listDir = direccionClienteCCBusiness.find(dirCli);
                if (listDir != null && !listDir.isEmpty()) {
                    i.getIncidencia().setDireccion(listDir.get(0).getDireccion());
                }
            }
        }
    }

    @GetMapping(path = "/find4Home")
    public List<IncidenciasPasosSPDTO> obtenerPorID() {
        try {
            GosUserDTO user = contextApp.getUser();
            List<AsignacionesSPDTO> asignaciones = null;
            List<AsignacionesUsuariosSPDTO> asigusu = asignacionesUsuariosSPBusiness.find(new AsignacionesUsuariosSPDTO(null, user.getUsername()));
            if (asigusu != null && !asigusu.isEmpty()) {
                asignaciones = new ArrayList<>();
                for (AsignacionesUsuariosSPDTO item : asigusu) {
                    asignaciones.add(item.getAsignacion());
                }
            }
            IncidenciasPasosSPDTO filtroIPasos = new IncidenciasPasosSPDTO();
            filtroIPasos.setAsignaciones(asignaciones);
            return getBusiness().find4Home(filtroIPasos);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/avanzarIncidencia")
    public void avanzarIncidencia(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            getBusiness().avanzarIncidencia(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerHistorico/{codIncidencia}")
    public List<IncidenciasPasosSPDTO> obtenerHistorico(@PathVariable Long codIncidencia) {
        try {
            return getBusiness().obtenerHistorico(new IncidenciasPasosSPDTO(codIncidencia));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/calendarioIncidencias")
    public List<IncidenciasPasosSPDTO> calendarioIncidencias(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            return getBusiness().calendarioIncidencias(dto);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search/info-extra/{size}")
    public List<IncidenciasPasosSPDTO> search(@RequestBody IncidenciasPasosSPDTO dto, @PathVariable int size) {
        List<IncidenciasPasosSPDTO> list = null;
        try {
            list = getBusiness().find(dto);
            if (size > 0)
                getBusiness().loadExtraData(list, 0, size);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }

    @PostMapping(path = "/search/tech")
    public List<IncidenciasPasosSPDTO> searchTech(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            return getBusiness().searchTech(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerCodSecMax/{codIncidencia}")
    public Long obtenerCodSecMax(@PathVariable Long codIncidencia) {
        try {
            return getBusiness().obtenerCodSecMax(new IncidenciasPasosSPDTO(codIncidencia));
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/lanzarNotificaciones")
    public void lanzarNotificaciones(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            getBusiness().lanzarNotificaciones(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }

    }

    @PostMapping(path = "/lanzarNotificaciones/{preSubject}")
    public void lanzarNotificacionesSubject(@RequestBody IncidenciasPasosSPDTO dto, @PathVariable String preSubject) {
        try {
            getBusiness().lanzarNotificaciones(dto, preSubject);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/loadExtraData")
    public List<IncidenciasPasosSPDTO> loadExtraData(@RequestBody List<IncidenciasPasosSPDTO> list) {
        try {
            if (list != null && !list.isEmpty())
                getBusiness().loadExtraData(list, 0, list.size());
            return list;
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }

    }

    @PostMapping(path = "/generarInformeNotificacion")
    public InputStream generarInformeNotificacion(@RequestBody IncidenciasPasosSPDTO dto) {
        InputStream is = null;
        try {
            NotificacionesSPDTO notif = new NotificacionesSPDTO();
            notif.setTipo(dto.getTipo());
            notif.setTrabajo(dto.getTrabajo());
            notif.setEstado(dto.getEstado());
            notif = notificacionesSPBusiness.obtenerNotificacion(notif);
            byte[] data = getBusiness().generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId());
            if (data != null) {
                is = new ByteArrayInputStream(data);
            }

        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return is;
    }

    @PostMapping(path = "/envioInformeNotificacion")
    public void envioInformeNotificacion(@RequestBody IncidenciasPasosSPDTO dto) {
        if (dto.getIncidencia() == null || dto.getIncidencia().getCliente() == null
                || StringUtils.isBlank(dto.getIncidencia().getCliente().getTxtEmail()))
            throw new BadRequestException();

        try {
            ParamGSDTO param = null;
            DecimalFormat fdc = new DecimalFormat(GosFormatter.Numerics.DEF_DECIMAL_FORMATO);

            SimpleDateFormat ffecha = new SimpleDateFormat(GosFormatter.Date.DATE_FORMAT);
            SimpleDateFormat fmesanio = new SimpleDateFormat(GosFormatter.Date.MYEAR_FORMAT);
            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(new Date());
            gc.add(GregorianCalendar.DAY_OF_YEAR, 15);
            MailDTO mdto = new MailDTO();

            NotificacionesSPDTO notif = new NotificacionesSPDTO();
            notif.setTipo(new TiposSPDTO(dto.getTipo().getId()));
            notif.setTrabajo(new TrabajosSPDTO(dto.getTrabajo().getId()));
            notif.setEstado(new EstadosSPDTO(dto.getEstado().getId()));
            notif = notificacionesSPBusiness.obtenerNotificacion(notif);
            String locale = clienteCCBusiness.obtenerLocale(dto.getIncidencia().getCliente());

            Map<String, String> map = new HashMap<>();

            if (notif != null && !StringUtils.isBlank(notif.getAsunto())) {
                mdto.setSubject(notif.getAsunto());
            } else {
                param = paramGSBusiness.obtenerParametro(
                        FinalParamGSEnum.IMPAGO_NOTIF_MAIL_SUBJECT_TRABAJO.getKey() + String.valueOf(dto.getTrabajo().getId()) + locale);
                if (param != null && !StringUtils.isBlank(param.getValor()))
                    mdto.setSubject(param.getValor());
                else
                    mdto.setSubject("Impago");

            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_TRABAJO.getKey() + String.valueOf(dto.getTrabajo().getId()));
            mdto.setTemplate(StringUtils.replace(param.getValor(), ".vm", locale + ".vm"));

            mdto.setMails(new ArrayList<>());
            mdto.getMails().add(dto.getIncidencia().getCliente().getTxtEmail());
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_ECERTIFICADO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                mdto.setBccmails(Arrays.asList(StringUtils.trim(param.getValor())));
            }

            map.put(Constantes.Mail.Body.Incidencias.CartaImpago.SUBJECT, mdto.getSubject());
            map.put(Constantes.Mail.Body.Incidencias.CartaImpago.MES_ANIO, fmesanio.format(dto.getIncidencia().getFactura().getFecEmision())); // fec
                                                                                                                                               // emision
            map.put(Constantes.Mail.Body.Incidencias.CartaImpago.FECHA_PAGO, ffecha.format(gc.getTime())); // fec vencimiento

            CarteraCODTO co = new CarteraCODTO();
            co.setCodCliente(dto.getIncidencia().getCliente().getId());
            map.put(Constantes.Mail.Body.Incidencias.CartaImpago.DEUDA_ACUMULADA, fdc.format(carteraCOBusiness.obtenerImporteClienteCartera(co)));

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIncidencia(dto.getIncidencia().getId());
            List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
            if (valorDeuda != null && !valorDeuda.isEmpty()) {
                map.put(Constantes.Mail.Body.Incidencias.CartaImpago.DEUDA_DEVUELTA, fdc.format(valorDeuda.get(0)));
            }

            map.put(Constantes.Mail.Body.Incidencias.CartaImpago.NOMBRE_CLIENTE, dto.getIncidencia().getCliente().getName());

            AttachementDTO attach = null;
            attach = new AttachementDTO();

            param = paramGSBusiness
                    .obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FNAME_TRABAJO.getKey() + String.valueOf(dto.getTrabajo().getId()) + locale);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                attach.setName(param.getValor());
            } else {
                attach.setName("Notificacion.pdf");
            }

            byte[] data = getBusiness().generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId());
            if (data != null) {
                attach.setData(data);
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FROM);
            try {
                if (param != null && !StringUtils.isBlank(param.getValor()) && EmailValidator.instance.validarMail(param.getValor())) {
                    clienteMailBusiness.sendMail(mdto, map, "", param.getValor(),
                            attach != null ? new AttachementDTO[] { attach } : new AttachementDTO[] {});
                } else {
                    clienteMailBusiness.sendMail(mdto, map, attach != null ? new AttachementDTO[] { attach } : new AttachementDTO[] {});
                }
            } catch (MailGosException mge) {
                logger.error(mge.getMessage(), mge);
                throw new InternalErrorException();
            }

        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/firmarIncidencia")
    public void firmarIncidencia(@RequestBody GestionDocumentalCCDTO dto) {
        if (dto.getBinFichero() == null && dto.getCodIncidencia() == null)
            throw new BadRequestException();
        try {
            byte[] file = getBusiness().generarParteConFirma(dto.getCodIncidencia(), dto.getBinFichero());
            if (file == null || file.length == 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL));
            GestionDocumentalCCDTO item = new GestionDocumentalCCDTO();
            item.setCodCliente(0l);
            item.setCodIncidencia(dto.getCodIncidencia());
            item.setBinFichero(file);
            item.setFecFichero(new Date());
            item.setName(StringUtils.isBlank(dto.getName())
                    ? ("PTF" + (new SimpleDateFormat(GosFormatter.Date.FILE_FORMAT).format(item.getFecFichero())) + ".PDF")
                    : dto.getName());
            item.setTipo(Constantes.ContentType.APPLICATION_PDF);
            // #{tipo, javaType=String,jdbcType=VARCHAR},
            gestionDocumentalCCBusiness.create(item);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/anvanzarIncidenciaTrabajo")
    public void anvanzarIncidenciaTrabajo(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            getBusiness().anvanzarIncidenciaTrabajo(dto);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
