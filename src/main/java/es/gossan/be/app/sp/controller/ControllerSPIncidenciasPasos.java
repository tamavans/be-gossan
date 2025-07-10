package es.gossan.be.app.sp.controller;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.config.ContextApp;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.BadRequestException;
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
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.kernel.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.app.co.cobros.business.IIntroCarteraCOBusiness;
import es.gossan.kernel.app.sp.data.business.IAsignacionesUsuariosSPBusiness;
import es.gossan.kernel.app.sp.data.business.INotificacionesSPBusiness;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasPasosSPMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.security.dto.GosUserDTO;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIASPASOS)
public class ControllerSPIncidenciasPasos extends BasicController<IncidenciasPasosSPDTO, IncidenciasPasosSPMapper, IIncidenciasPasosSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPIncidenciasPasos.class);

    private final ContextApp contextApp;
    private final IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness;
    private final IParamGSBusiness paramGSBusiness;
    private final INotificacionesSPBusiness notificacionesSPBusiness;
    private final IClienteCCBusiness clienteCCBusiness;
    private final IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private final IAbonadosCCBusiness abonadosCCBusiness;
    private final ICarteraCOBusiness carteraCOBusiness;
    private final IIntroCarteraCOBusiness introCarteraCOBusiness;
    private final IMailBusiness mailBusiness;

    @Autowired
    public ControllerSPIncidenciasPasos( //
            IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness, //
            ContextApp contextApp, //
            IAsignacionesUsuariosSPBusiness asignacionesUsuariosSPBusiness, //
            IParamGSBusiness paramGSBusiness, //
            INotificacionesSPBusiness //
            notificacionesSPBusiness, //
            IClienteCCBusiness clienteCCBusiness, //
            IDireccionClienteCCBusiness direccionClienteCCBusiness, //
            IAbonadosCCBusiness abonadosCCBusiness, //
            ICarteraCOBusiness carteraCOBusiness, //
            IIntroCarteraCOBusiness introCarteraCOBusiness, //
            IMailBusiness mailBusiness //
    ) {
        super();

        super.setBusiness(incidenciasPasosSPBusiness);

        this.contextApp = contextApp;
        this.asignacionesUsuariosSPBusiness = asignacionesUsuariosSPBusiness;
        this.paramGSBusiness = paramGSBusiness;
        this.notificacionesSPBusiness = notificacionesSPBusiness;
        this.clienteCCBusiness = clienteCCBusiness;
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
        this.abonadosCCBusiness = abonadosCCBusiness;
        this.carteraCOBusiness = carteraCOBusiness;
        this.introCarteraCOBusiness = introCarteraCOBusiness;
        this.mailBusiness = mailBusiness;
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
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PutMapping(path = "/avanzarIncidencia")
    public void avanzarIncidencia(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            getBusiness().avanzarIncidencia(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerHistorico/{codIncidencia}")
    public List<IncidenciasPasosSPDTO> obtenerHistorico(@PathVariable Long codIncidencia) {
        try {
            return getBusiness().obtenerHistorico(new IncidenciasPasosSPDTO(codIncidencia));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/calendarioIncidencias")
    public List<IncidenciasPasosSPDTO> calendarioIncidencias(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            return getBusiness().calendarioIncidencias(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search/info-extra/{size}")
    public List<IncidenciasPasosSPDTO> search(@RequestBody IncidenciasPasosSPDTO dto, @PathVariable int size) {
        try {
            List<IncidenciasPasosSPDTO> list = getBusiness().find(dto);

            if (size > 0)
                getBusiness().loadExtraData(list, 0, size);

            return list;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search/tech")
    public List<IncidenciasPasosSPDTO> searchTech(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            return getBusiness().searchTech(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerCodSecMax/{codIncidencia}")
    public Long obtenerCodSecMax(@PathVariable Long codIncidencia) {
        try {
            return getBusiness().obtenerCodSecMax(new IncidenciasPasosSPDTO(codIncidencia));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/lanzarNotificaciones")
    public void lanzarNotificaciones(@RequestBody IncidenciasPasosSPDTO dto) {
        try {

            if (dto.getIncidencia() != null && dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getId() != null)
                dto.getIncidencia().setAbonado(abonadosCCBusiness.findById(dto.getIncidencia().getAbonado()));

            getBusiness().lanzarNotificaciones(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/lanzarNotificaciones/{preSubject}")
    public void lanzarNotificacionesSubject(@RequestBody IncidenciasPasosSPDTO dto, @PathVariable String preSubject) {
        try {

            if (dto.getIncidencia() != null && dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getId() != null)
                dto.getIncidencia().setAbonado(abonadosCCBusiness.findById(dto.getIncidencia().getAbonado()));

            getBusiness().lanzarNotificaciones(dto, preSubject);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/loadExtraData")
    public List<IncidenciasPasosSPDTO> loadExtraData(@RequestBody List<IncidenciasPasosSPDTO> list) {
        try {
            if (list != null && !list.isEmpty())
                getBusiness().loadExtraData(list, 0, list.size());
            return list;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/generarInformeNotificacion")
    public InputStream generarInformeNotificacion(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            NotificacionesSPDTO notif = new NotificacionesSPDTO();
            notif.setTipo(dto.getTipo());
            notif.setTrabajo(dto.getTrabajo());
            notif.setEstado(dto.getEstado());
            notif = notificacionesSPBusiness.obtenerNotificacion(notif);

            byte[] data = getBusiness().generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId());

            InputStream is = null;

            if (data != null) {
                is = new ByteArrayInputStream(data);
            }

            return is;
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/envioInformeNotificacion")
    public void envioInformeNotificacion(@RequestBody IncidenciasPasosSPDTO dto) {
        if (dto.getIncidencia() == null || dto.getIncidencia().getCliente() == null
                || StringUtils.isBlank(dto.getIncidencia().getCliente().getTxtEmail()))
            throw new BadRequestException();

        try {
            ParamGSDTO param = null;
            DecimalFormat fdc = new DecimalFormat(Constantes.DecimalFormat.DECIMAL_TWO_PLACES);

            SimpleDateFormat ffecha = new SimpleDateFormat(Constantes.DateFormat.EU_DATE);
            SimpleDateFormat fmesanio = new SimpleDateFormat(Constantes.DateFormat.MONTH_YEAR);
            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(new Date());
            gc.add(Calendar.DAY_OF_YEAR, 15);
            MailDTO mdto = new MailDTO();

            NotificacionesSPDTO notif = new NotificacionesSPDTO();
            notif.setTipo(new TiposSPDTO(dto.getTipo().getId()));
            notif.setTrabajo(new TrabajosSPDTO(dto.getTrabajo().getId()));
            notif.setEstado(new EstadosSPDTO(dto.getEstado().getId()));
            notif = notificacionesSPBusiness.obtenerNotificacion(notif);
            Locale locale = clienteCCBusiness.findLocale(dto.getIncidencia().getCliente());

            String localeStr = locale == null ? "" : "_" + locale.toString();

            Map<String, String> map = new HashMap<>();

            if (notif != null && !StringUtils.isBlank(notif.getAsunto())) {
                mdto.setSubject(notif.getAsunto());
            } else {
                param = paramGSBusiness.obtenerParametro(
                        FinalParamGSEnum.IMPAGO_NOTIF_MAIL_SUBJECT_TRABAJO.getKey() + String.valueOf(dto.getTrabajo().getId()) + localeStr);
                if (param != null && !StringUtils.isBlank(param.getValor()))
                    mdto.setSubject(param.getValor());
                else
                    mdto.setSubject("Impago");

            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_TRABAJO.getKey() + String.valueOf(dto.getTrabajo().getId()));
            mdto.setTemplate(new FileDTO(StringUtils.replace(param.getValor(), ".vm", localeStr + ".vm")));

            mdto.setMails(new ArrayList<>());
            mdto.getMails().add(dto.getIncidencia().getCliente().getTxtEmail());
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_ECERTIFICADO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                mdto.setBccmails(Arrays.asList(StringUtils.trim(param.getValor())));
            }

            map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_SUBJECT, mdto.getSubject());
            map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_MES_ANIO, fmesanio.format(dto.getIncidencia().getFactura().getFecEmision())); // fec
            // emision
            map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_FECHA_PAGO, ffecha.format(gc.getTime())); // fec vencimiento

            CarteraCODTO co = new CarteraCODTO();
            co.setCodCliente(dto.getIncidencia().getCliente().getId());
            map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_DEUDA_ACUMULADA, fdc.format(carteraCOBusiness.obtenerImporteClienteCartera(co)));

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIncidencia(dto.getIncidencia().getId());
            List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
            if (valorDeuda != null && !valorDeuda.isEmpty()) {
                map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_DEUDA_DEVUELTA, fdc.format(valorDeuda.get(0)));
            }

            map.put(Constantes.Mail.Templates.CartaImpago.BODY_KEY_NOMBRE_CLIENTE, dto.getIncidencia().getCliente().getName());

            FileDTO attach = null;
            attach = new FileDTO();

            param = paramGSBusiness.obtenerParametro(
                    FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FNAME_TRABAJO.getKey() + String.valueOf(dto.getTrabajo().getId()) + localeStr);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                attach.setName(param.getValor());
            } else {
                attach.setName("Notificacion.pdf");
            }

            byte[] data = getBusiness().generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId());
            if (data != null) {
                attach.setData(data);
            }

            if (attach != null) {
                mdto.setAttachements(Collections.singletonList(attach));
            }

            mdto.setParamsTemplate(map);

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPAGO_NOTIF_MAIL_FROM);
            if (param != null && !StringUtils.isBlank(param.getValor()) && EmailValidator.instance.validarMail(param.getValor())) {
                mdto.setFrom(param.getValor());
            }

            mailBusiness.configFromCliente(dto.getIncidencia().getCliente().getId());
            mailBusiness.sendMail(mdto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/firmarIncidencia")
    public void firmarIncidencia(@RequestBody GestionDocumentalCCDTO gestionDocumental) {
        try {
            getBusiness().firmarIncidencia(gestionDocumental);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * @deprecated 2025-07-10 - La APP de técnicos requiere la barra final, mientras se modifica la APP permitimos el acceso.
     */
    @Deprecated(since = "3.0")
    @ApiIgnore
    @PostMapping(path = "/firmarIncidencia/")
    public void firmarIncidenciaDeprecate(@RequestBody GestionDocumentalCCDTO gestionDocumental) {
        try {
            getBusiness().firmarIncidencia(gestionDocumental);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/anvanzarIncidenciaTrabajo")
    public void anvanzarIncidenciaTrabajo(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            getBusiness().anvanzarIncidenciaTrabajo(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @Override
    protected void beforeCreateBusiness(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException, ApiException {

        super.beforeCreateBusiness(dto);

        if (dto.getIncidencia() != null && dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getId() != null)
            dto.getIncidencia().setAbonado(abonadosCCBusiness.findById(dto.getIncidencia().getAbonado()));
    }

    @Override
    protected void beforeUpdateBusiness(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException, ApiException {
        super.beforeUpdateBusiness(dto);

        if (dto.getIncidencia() != null && dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getId() != null)
            dto.getIncidencia().setAbonado(abonadosCCBusiness.findById(dto.getIncidencia().getAbonado()));

    }
}
