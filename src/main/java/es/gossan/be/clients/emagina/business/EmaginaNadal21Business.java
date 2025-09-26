package es.gossan.be.clients.emagina.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusDTO;
import es.gossan.common.dto.app.it.tvup.UserTVPlusReadDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.dto.mail.FileDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.kernel.app.it.tvup.ITVPlusBusiness;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("emaginaNadal21Business")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EmaginaNadal21Business implements IEmaginaNadal21Business {

    private static final long CODI_RETORN_DESCO_CAMPANYA_TV_NADAL_21 = 27l;

    private static final Logger logger = LoggerFactory.getLogger(EmaginaNadal21Business.class);

    @Autowired(required = true)
    private IUtilsMessages utilsMessages;

    @Autowired
    private IClienteCCBusiness clienteCCBusiness;
    @Autowired
    private IAbonadosCCBusiness abonadosCCBusiness;
    @Autowired
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    @Autowired
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    @Autowired
    private ITVPlusBusiness tvplusBusiness;
    @Autowired
    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    @Autowired
    private IMailBusiness mailBusiness;

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRES_NEW)
    public void contratarEmaginaTvNadal21(Long codCliente) throws RuleException, BusinessException, ApiException {
        ClienteCCDTO cliente = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(codCliente));

        if (cliente == null || cliente.getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));

        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setCliente(cliente);
        abonado.setPaquete(new PaquetesMKDTO(Constantes.Packages.Emagina.EMAGINA_PROMO_TV_NADAL_21));

        List<AbonadosCCDTO> list = abonadosCCBusiness.find(abonado);

        if (list == null || list.isEmpty()) {
            Date now = UtilsEnum.instance.limpiarFecha(new Date());

            // configuración de abonado
            abonado.setTxtTerminal("TV NADAL 21 - " + cliente.getId());
            abonado.setFecInstalacion(now);
            abonado.setFechaOperacion(now);
            List<DireccionClienteCCDTO> direcciones = direccionClienteCCBusiness.find(new DireccionClienteCCDTO(cliente,
                    DireccionCCDTO.builder().tipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValue())).build()));
            abonado.setDireccion(direcciones.get(0).getDireccion());
            abonado.setCiclo(cliente.getCiclo());
            abonado.setHistorico(false);

            abonado.setFecInstalacion(now);
            abonado.setFechaOperacion(now);
            abonado.setHistorico(Boolean.FALSE);
            abonado.setServicios(new ArrayList<>());

            // contratación servicio premium promo
            abonado.getServicios().add(createAbonadoServicio(abonado, now, Constantes.Packages.Emagina.EMAGINA_PROMO_TV_NADAL_21,
                    Constantes.Services.Emagina.EMAGINA_TV_PREMIUM_PROMO));

            abonado = abonadosCCBusiness.create(abonado);

            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EMAGINA_TV_PREMIUM);
            if (p == null || StringUtils.isBlank(p.getValor())) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FinalParamGSEnum.EMAGINA_TV_PREMIUM.name() + " null");
            }

            UserTVPlusDTO userTvPlus = createUserTVPlus(cliente, abonado, p.getValor());

            userTvPlus = tvplusBusiness.createUser(userTvPlus);

            AbonadoAtributoCCDTO atributo = new AbonadoAtributoCCDTO(
                    AbonadosCCDTO.builder().id(abonado.getId()).cliente(new ClienteCCDTO(cliente.getId())).build());
            atributo.setAtributo(new AtributosDTO(Constantes.Atributos.TV_PLUS_ID));
            atributo.setValue(userTvPlus.getId());
            abonadoAtributoCCBusiness.create(atributo);

            enviarCorreo(abonado.getId(), "envio_contratarEmaginaTvNadal21.vm", "Tot a punt per gaudir de la teva TV Prèmium!");
        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EMAGINA_TVUP_ALTA));
        }
    }

    private UserTVPlusDTO createUserTVPlus(ClienteCCDTO cliente, AbonadosCCDTO abonado, String planTvup) throws BusinessException {
        UserTVPlusDTO userTvPlus = new UserTVPlusDTO();

        Map<Long, String> mapAbonadoAtributos = abonado.getAttributeMap();

        if (mapAbonadoAtributos.containsKey(Constantes.Atributos.TV_PLUS_ID)) {
            userTvPlus.setId(mapAbonadoAtributos.get(Constantes.Atributos.TV_PLUS_ID));

            UserTVPlusReadDTO userTvPlusRead = tvplusBusiness.getUser(userTvPlus);

            userTvPlus.setUsername(userTvPlusRead.getUsername());
        } else {
            userTvPlus.setUsername(StringUtils.substringAfterLast(UUID.randomUUID().toString(), "-"));
        }

        userTvPlus.setName(cliente.getName());
        userTvPlus.setDni(cliente.getTxtIndfiscal());
        userTvPlus.setCity(abonado.getDireccion().getLocalidad().getName());
        userTvPlus.setPostcode(abonado.getDireccion().getCodPostal());

        String telefonos = null;
        if (!StringUtils.isBlank(cliente.getTxtNumtelf1())) {
            telefonos = cliente.getTxtNumtelf1();
        }
        if (!StringUtils.isBlank(cliente.getTxtNumtelf2())) {
            telefonos = (telefonos != null) ? (telefonos + UtilsEnum.TOKEN_PTOCOMA + cliente.getTxtNumtelf2()) : cliente.getTxtNumtelf2();
        }
        Optional<String> value = Arrays.stream(UtilsEnum.instance.tokenizer(telefonos)).filter(t -> UtilsEnum.instance.esTelefono(t)).findFirst();

        if (value.isPresent())
            userTvPlus.setMobile(value.get());

        value = Arrays.stream(UtilsEnum.instance.tokenizer(cliente.getTxtEmail())).filter(m -> EmailValidator.instance.validarMail(m)).findFirst();
        if (value.isPresent())
            userTvPlus.setEmail(value.get());

        userTvPlus.setPlan(planTvup);

        return userTvPlus;
    }

    private AbonadoServicioCCDTO createAbonadoServicio(AbonadosCCDTO abonado, Date fecDesde, long codPaquete, long codServicio)
            throws BusinessException, RuleException, ApiException {
        PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO(new ServiciosMKDTO(codServicio, null));
        ps.setPaquete(new PaquetesMKDTO(codPaquete));
        ps = paqueteServicioMKBusiness.findById(ps);
        AbonadoServicioCCDTO abonadoServicio = new AbonadoServicioCCDTO(abonado);
        abonadoServicio.setFecDesde(fecDesde);
        abonadoServicio.setFecHasta(null);
        abonadoServicio.setImpPrecio(0d);
        abonadoServicio.setIndFacturable(1);
        abonadoServicio.setName(ps.getServicio().getName());
        abonadoServicio.setServicio(ps.getServicio());
        return abonadoServicio;
    }

    private void controlEmaginaTvNadal21ChangeEmagineTvPremiumPromoToEmaginaTvFree(long codAbonado)
            throws BusinessException, RuleException, ApiException {
        AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));

        if (abonado.getPaquete() == null //
                || abonado.getPaquete().getId() == null//
                || !abonado.getPaquete().getId().equals(Constantes.Packages.Emagina.EMAGINA_PROMO_TV_NADAL_21)) {

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "El abonado " + abonado.getId() + " no tiene el paquete " + Constantes.Packages.Emagina.EMAGINA_PROMO_TV_NADAL_21);
        }

        abonado.setAtributos(abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(abonado)));

        if (!abonado.getAttributeMap().containsKey(Constantes.Atributos.TV_PLUS_ID)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "El abonado " + abonado.getId() + " no tiene el atributo " + Constantes.Atributos.TV_PLUS_ID);
        }

        Date now = UtilsEnum.instance.limpiarFecha(new Date());

        if (abonado.getFecBaja() != null && !now.before(abonado.getFecBaja())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El abonado " + abonado.getId() + " está en baja");
        }

        abonado.setServicios(abonadoServicioCCBusiness.find(new AbonadoServicioCCDTO(abonado)));

        if (abonado.getServicios() == null || abonado.getServicios().isEmpty()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El abonado " + abonado.getId() + " no tiene servicios opcionales");
        }

        AbonadoServicioCCDTO abonadoServicioEmaginaTvFree = null;
        AbonadoServicioCCDTO abonadoServicioEmaginaTvPremiumPromo = null;

        for (AbonadoServicioCCDTO abonadoServicioLoop : abonado.getServicios()) {
            if (abonadoServicioLoop.getServicio().getId().equals(Constantes.Services.Emagina.EMAGINA_TV_FREE)) {
                abonadoServicioEmaginaTvFree = abonadoServicioLoop;
            } else if (abonadoServicioLoop.getServicio().getId().equals(Constantes.Services.Emagina.EMAGINA_TV_PREMIUM_PROMO)) {
                abonadoServicioEmaginaTvPremiumPromo = abonadoServicioLoop;
            }
        }

        if (abonadoServicioEmaginaTvPremiumPromo == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    "El abonado " + abonado.getId() + " no tiene el servicio " + Constantes.Services.Emagina.EMAGINA_TV_PREMIUM_PROMO);
        }

        abonadoServicioEmaginaTvPremiumPromo.setFecHasta(now);

        if (abonadoServicioEmaginaTvFree == null) {
            abonado.getServicios().add(createAbonadoServicio(abonado, now, Constantes.Packages.Emagina.EMAGINA_PROMO_TV_NADAL_21,
                    Constantes.Services.Emagina.EMAGINA_TV_FREE));
        } else {
            abonadoServicioEmaginaTvFree.setFecDesde(now);
            abonadoServicioEmaginaTvFree.setFecHasta(null);
            abonadoServicioEmaginaTvFree.setImpPrecio(0d);
        }

        abonadosCCBusiness.modify(abonado);

        ClienteCCDTO cliente = clienteCCBusiness.findById(abonado.getCliente());

        ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EMAGINA_TV_FREE);
        if (p == null || StringUtils.isBlank(p.getValor())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El parámetro " + FinalParamGSEnum.EMAGINA_TV_FREE.name() + " es nulo");
        }

        UserTVPlusDTO userTvPlus = createUserTVPlus(cliente, abonado, p.getValor());

        tvplusBusiness.updateUser(userTvPlus);
    }

    private void enviarCorreo(long codAbonado, String template, String subject) throws BusinessException, RuleException, ApiException {
        try {
            AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));
            abonado.setAtributos(abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(codAbonado))));
            abonado.setCliente(clienteCCBusiness.findById(abonado.getCliente()));

            if (StringUtils.isNoneBlank(abonado.getCliente().getTxtEmail())) {
                Map<String, Object> params = new HashMap<>();

                Map<Long, String> atributos = abonado.getAttributeMap();

                if (atributos.containsKey(CODI_RETORN_DESCO_CAMPANYA_TV_NADAL_21)) {
                    params.put("codigo_devolucion", atributos.get(CODI_RETORN_DESCO_CAMPANYA_TV_NADAL_21));
                } else {
                    params.put("codigo_devolucion", "");
                }

                MailDTO mail = new MailDTO();
                mail.setSubject(subject);
                mail.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(abonado.getCliente().getTxtEmail())));
                mail.setTemplate(new FileDTO(template));
                mail.setParamsTemplate(params);

                mailBusiness.configFromGsParam();
                mailBusiness.sendMail(mail);
            }
        } catch (ApiMailException | BusinessMailException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void controlEmaginaTvNadal21LogAddMessage(StringBuilder logs, String message) {
        SimpleDateFormat sdfLog = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss,SSS");
        logs.append(sdfLog.format(new Date()));
        logs.append(" - ");
        logs.append(message);
        logs.append(System.getProperty("line.separator"));
    }

    @Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRES_NEW)
    public void controlEmaginaTvNadal21AbonadoServicio(AbonadoServicioCCDTO abonadoServicio, int meses, int dias, StringBuilder logs) {
        try {
            Date now = UtilsEnum.instance.limpiarFecha(new Date());

            if (abonadoServicio.getFecHasta() == null) {
                controlEmaginaTvNadal21LogAddMessage(logs, "Inicio abonado " + abonadoServicio.getAbonado().getId());

                Calendar calendar = Calendar.getInstance();

                calendar.setTime(abonadoServicio.getFecDesde());
                calendar.add(Calendar.MONTH, meses);
                calendar.add(Calendar.DAY_OF_MONTH, dias);

                if (now.after(calendar.getTime())) {
                    controlEmaginaTvNadal21ChangeEmagineTvPremiumPromoToEmaginaTvFree(abonadoServicio.getAbonado().getId());
                    controlEmaginaTvNadal21LogAddMessage(logs, "Se realiza el cambio de servicio a EmaginaTvFree");
                    enviarCorreo(abonadoServicio.getAbonado().getId(), "envio_controlEmaginaTvNadal21Finalizacion.vm",
                            "La teva prova TV Prèmium ha acabat, però...");
                    controlEmaginaTvNadal21LogAddMessage(logs, "Se notifica la finalización del servicio EmaginaTvPremium");
                } else {
                    calendar.add(Calendar.DAY_OF_MONTH, -7);

                    if (now.compareTo(calendar.getTime()) == 0) {
                        enviarCorreo(abonadoServicio.getAbonado().getId(), "envio_controlEmaginaTvNadal21ProximaFinalizacion.vm",
                                "Uns dies més per gaudir de la teva TV Prèmium!");
                        controlEmaginaTvNadal21LogAddMessage(logs, "Se notifica la próxima finalización del servicio EmaginaTvPremium");
                    } else {
                        controlEmaginaTvNadal21LogAddMessage(logs,
                                "En promoción, fecha de inicio " + (new SimpleDateFormat("yyyy-MM-dd").format(abonadoServicio.getFecDesde())));
                    }
                }

                controlEmaginaTvNadal21LogAddMessage(logs, "Fin abonado " + abonadoServicio.getAbonado().getId());
                logs.append(System.getProperty("line.separator"));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);

            controlEmaginaTvNadal21LogAddMessage(logs, e.toString());
        }
    }

    @Override
    public String controlEmaginaTvNadal21(Integer meses, Integer dias) throws BusinessException, RuleException, ApiException {
        AbonadoServicioCCDTO abonadoServicioFind = new AbonadoServicioCCDTO();
        abonadoServicioFind.setServicio(new ServiciosMKDTO(Constantes.Services.Emagina.EMAGINA_TV_PREMIUM_PROMO));
        List<AbonadoServicioCCDTO> listAbonadoServicioEmaginaTvPremiumPromo = abonadoServicioCCBusiness.find(abonadoServicioFind);

        StringBuilder logs = new StringBuilder();

        for (AbonadoServicioCCDTO abonadoServicioEmaginaTvPremiumPromoLoop : listAbonadoServicioEmaginaTvPremiumPromo) {
            controlEmaginaTvNadal21AbonadoServicio(abonadoServicioEmaginaTvPremiumPromoLoop, meses, dias, logs);
        }

        return logs.toString();
    }
}
