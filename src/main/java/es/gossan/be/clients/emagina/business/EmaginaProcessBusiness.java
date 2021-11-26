package es.gossan.be.clients.emagina.business;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadoServicioCCBusiness;
import es.gossan.be.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.be.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.be.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.be.clients.emagina.dto.RecepcionConfirmacionContrato;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.it.tvup.ITVPlusBusiness;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.EstadosDocumentoEnum;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;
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
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;

@Component("emaginaProcessBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EmaginaProcessBusiness implements IEmaginaProcessBusiness {

    private static final Logger logger = Logger.getLogger(EmaginaProcessBusiness.class);

    private static final String CONF_CONTRATO_CLAUSULA_ACEPTADA = "aceptada";
    private static final String CONF_CONTRATO_ESTADO = "firmada";
    private static final String ATR_SI = "Sí";
    private static final String ATR_NO = "No";

    @Autowired(required = true)
    private IUtilsMessages utilsMessages;

    @Autowired
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    @Autowired
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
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
    private IClienteMailBusiness clienteMailBusiness;

    public void confirmarContrato(RecepcionConfirmacionContrato dto) throws RuleException, BusinessException {

        GestionDocumentalCCDTO documento = gestionDocumentalCCBusiness.findById(new GestionDocumentalCCDTO(dto.getIdDocumento()));
        if (documento != null) {

            if (CONF_CONTRATO_ESTADO.equalsIgnoreCase(dto.getEstado())) {
                ClienteCCDTO cliente = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(documento.getCodCliente()));
                String locale = clienteCCBusiness.obtenerLocale(cliente);

                documento.setBinFichero(Base64.getDecoder().decode(dto.getCertificado()));
                documento.setDescription("Estado: " + dto.getEstado());
                documento.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValor());
                gestionDocumentalCCBusiness.modify(documento);
                documento = null;

                // Clausula Comercial
                ClienteAtributoCCDTO atributo = new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.Atributos.EMAGINA_CLAUSULA_COMERCIAL));
                if (CONF_CONTRATO_CLAUSULA_ACEPTADA.equalsIgnoreCase(dto.getClausula_comercial())) {
                    atributo.setName(ATR_SI);
                } else {
                    atributo.setName(ATR_NO);
                }
                atributo.setFecSistema(new Date());
                clienteAtributoCCBusiness.persistir(atributo);

                // calusula perfil
                atributo = new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.Atributos.EMAGINA_CLAUSULA_PERFIL));
                if (CONF_CONTRATO_CLAUSULA_ACEPTADA.equalsIgnoreCase(dto.getClausula_perfil())) {
                    atributo.setName(ATR_SI);
                } else {
                    atributo.setName(ATR_NO);
                }
                atributo.setFecSistema(new Date());
                clienteAtributoCCBusiness.persistir(atributo);

                // calusula grupo
                atributo = new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.Atributos.EMAGINA_CLAUSULA_GRUPO));
                if (CONF_CONTRATO_CLAUSULA_ACEPTADA.equalsIgnoreCase(dto.getClausula_grup())) {
                    atributo.setName(ATR_SI);
                } else {
                    atributo.setName(ATR_NO);
                }
                atributo.setFecSistema(new Date());
                clienteAtributoCCBusiness.persistir(atributo);

                List<GestionDocumentalCCDTO> list = gestionDocumentalCCBusiness.find(
                        new GestionDocumentalCCDTO().setCodClienteObject(cliente.getCodCliente()).setNameDoc(String.valueOf(dto.getIdDocumento()))
                                .setTipoObject("VENTA_CONFIRMADA").setIndEstadoObject(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValor()));
                if (list != null && !list.isEmpty()) {
                    documento = list.get(0);

                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_GRANOLLERS_VENTAS_NOMBRE_ADJUNTO.getKey() + locale);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        documento.setName(param.getValor());
                    } else {
                        documento.setName("Contracte");
                    }
                    documento.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValor());
                    gestionDocumentalCCBusiness.modify(documento);
                }
                list = null;

            } else {
                documento.setDescription("NO ACEPTADO");
                gestionDocumentalCCBusiness.delete(documento);
                List<GestionDocumentalCCDTO> list = gestionDocumentalCCBusiness
                        .find(new GestionDocumentalCCDTO().setCodClienteObject(documento.getCodCliente())
                                .setNameDoc(String.valueOf(documento.getId())).setTipoObject("VENTA_CONFIRMADA"));
                if (list != null && !list.isEmpty()) {
                    gestionDocumentalCCBusiness.modify(list.get(0));
                }
            }

        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

    }

    public void instalacionTVUP(Long codCliente) throws RuleException, BusinessException {

        ClienteCCDTO basic = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(codCliente));

        if (basic == null || basic.getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));

        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setCliente(basic);
        abonado.setPaquete(new PaquetesMKDTO(Constantes.Packages.Emagina.EMAGINA_TV_UP));

        List<AbonadosCCDTO> list = abonadosCCBusiness.find(abonado);

        if (list == null || list.isEmpty()) {
            // configuración de abonado
            abonado.setTxtTerminal("TVUP " + String.valueOf(basic.getId()));
            abonado.setFecInstalacion(new Date());
            abonado.setFechaOperacion(new Date());
            List<DireccionClienteCCDTO> direcciones = direccionClienteCCBusiness.find(new DireccionClienteCCDTO(basic,
                    new DireccionCCDTO().setTipoDireccionObject(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValor()))));
            abonado.setDireccion(direcciones.get(0).getDireccion());
            abonado.setCiclo(basic.getCiclo());
            abonado.setHistorico(false);

            AbonadoServicioCCDTO abServicio = null;
            abonado.setFecInstalacion(new Date());
            abonado.setFechaOperacion(new Date());
            abonado.setHistorico(Boolean.FALSE);
            abonado.setServicios(new ArrayList<>());

            // contratación servicio básico gratuito.
            PaqueteServicioMKDTO ps = new PaqueteServicioMKDTO(new ServiciosMKDTO(Constantes.Services.Emagina.EMAGINA_TV_ADVANCE_FREE, null));
            ps.setPaquete(new PaquetesMKDTO(Constantes.Packages.Emagina.EMAGINA_TV_UP));
            ps = paqueteServicioMKBusiness.findById(ps);
            abServicio = new AbonadoServicioCCDTO(abonado);
            abServicio.setFecDesde(new Date());
            abServicio.setFecHasta(null);
            abServicio.setImpPrecio(0d);
            abServicio.setIndFacturable(1);
            abServicio.setName(ps.getServicio().getName());
            abServicio.setServicio(ps.getServicio());
            abonado.getServicios().add(abServicio);

            abonado = abonadosCCBusiness.create(abonado);

            UserTVPlusDTO dto = new UserTVPlusDTO();

            dto = new UserTVPlusDTO();
            dto.setName(basic.getName());
            dto.setDni(basic.getTxtIndfiscal());
            dto.setCity(abonado.getDireccion().getLocalidad().getName());
            dto.setPostcode(abonado.getDireccion().getCodPostal());
            String telefonos = null;
            if (!StringUtils.isBlank(basic.getTxtNumtelf1())) {
                telefonos = basic.getTxtNumtelf1();
            }
            if (!StringUtils.isBlank(basic.getTxtNumtelf2())) {
                telefonos = (telefonos != null) ? (telefonos + UtilsEnum.TOKEN_PTOCOMA + basic.getTxtNumtelf2()) : basic.getTxtNumtelf2();
            }
            Optional<String> value = Arrays.stream(UtilsEnum.instance.tokenizer(telefonos)).filter(t -> UtilsEnum.instance.esTelefono(t)).findFirst();
            if (value.isPresent())
                dto.setMobile(value.get());
            value = Arrays.stream(UtilsEnum.instance.tokenizer(basic.getTxtEmail())).filter(m -> EmailValidator.instance.validarMail(m)).findFirst();
            if (value.isPresent())
                dto.setEmail(value.get());
            ParamGSDTO p = paramGSBusiness.obtenerParametro(FinalParamGSEnum.EMAGINA_TVPLUS_PLAN_FREE);
            if (p == null || StringUtils.isBlank(p.getValor())) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), FinalParamGSEnum.EMAGINA_TVPLUS_PLAN_FREE.name() + " null");
            }
            dto.setPlan(p.getValor());
            dto.setUsername(StringUtils.substringAfterLast(UUID.randomUUID().toString(), "-"));

            dto = tvplusBusiness.createUser(dto);
            // dto.setId("a32156498");
            AbonadoAtributoCCDTO atributo = new AbonadoAtributoCCDTO(
                    new AbonadosCCDTO(abonado.getId()).setClienteObject(new ClienteCCDTO(basic.getId())));
            atributo.setAtributo(new AtributosDTO(Constantes.Atributos.TV_PLUS_ID));
            atributo.setName(dto.getId());
            abonadoAtributoCCBusiness.create(atributo);

        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EMAGINA_TVUP_ALTA));
        }

    }

    @Override
    public void contratarEmaginaTvNadal21(Long codCliente) throws RuleException, BusinessException {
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
                    new DireccionCCDTO().setTipoDireccionObject(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValor()))));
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
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), FinalParamGSEnum.EMAGINA_TV_PREMIUM.name() + " null");
            }

            UserTVPlusDTO userTvPlus = createUserTVPlus(cliente, abonado, p.getValor());

            userTvPlus = tvplusBusiness.createUser(userTvPlus);

            AbonadoAtributoCCDTO atributo = new AbonadoAtributoCCDTO(
                    new AbonadosCCDTO(abonado.getId()).setClienteObject(new ClienteCCDTO(cliente.getId())));
            atributo.setAtributo(new AtributosDTO(Constantes.Atributos.TV_PLUS_ID));
            atributo.setName(userTvPlus.getId());
            abonadoAtributoCCBusiness.create(atributo);

            contratarEmaginaTvNadal21EnviarCorreo(abonado.getId());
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
            throws BusinessException, RuleException {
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

    @Override
    public void controlEmaginaTvNadal21ChangeEmagineTvPremiumPromoToEmaginaTvFree(long codAbonado) throws BusinessException, RuleException {
        AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));

        if (abonado.getPaquete() == null //
                || abonado.getPaquete().getId() == null//
                || !abonado.getPaquete().getId().equals(Constantes.Packages.Emagina.EMAGINA_PROMO_TV_NADAL_21)) {

            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El abonado " + abonado.getId() + " no tiene el paquete " + Constantes.Packages.Emagina.EMAGINA_PROMO_TV_NADAL_21);
        }

        abonado.setAtributos(abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(abonado)));

        if (!abonado.getAttributeMap().containsKey(Constantes.Atributos.TV_PLUS_ID)) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El abonado " + abonado.getId() + " no tiene el atributo " + Constantes.Atributos.TV_PLUS_ID);
        }

        Date now = UtilsEnum.instance.limpiarFecha(new Date());

        if (abonado.getFecBaja() != null && !now.before(abonado.getFecBaja())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "El abonado " + abonado.getId() + " está en baja");
        }

        abonado.setServicios(abonadoServicioCCBusiness.find(new AbonadoServicioCCDTO(abonado)));

        if (abonado.getServicios() == null || abonado.getServicios().isEmpty()) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El abonado " + abonado.getId() + " no tiene servicios opcionales");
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
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El abonado " + abonado.getId() + " no tiene el servicio " + Constantes.Services.Emagina.EMAGINA_TV_PREMIUM_PROMO);
        }

        if (abonadoServicioEmaginaTvPremiumPromo.getFecBaja() != null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El servicio " + Constantes.Services.Emagina.EMAGINA_TV_PREMIUM_PROMO + " del abonado " + abonado.getId() + " está en baja");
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
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "El parámetro " + FinalParamGSEnum.EMAGINA_TV_FREE.name() + " es nulo");
        }

        UserTVPlusDTO userTvPlus = createUserTVPlus(cliente, abonado, p.getValor());

        tvplusBusiness.updateUser(userTvPlus);
    }

    @Override
    public void controlEmaginaTvNadal21EnviarCorreoProximaFinalizacion(long codAbonado) throws BusinessException, RuleException {
        try {
            AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));
            ClienteCCDTO cliente = clienteCCBusiness.findById(abonado.getCliente());

            if (StringUtils.isNoneBlank(cliente.getTxtEmail())) {

                Map<String, Object> values = new HashMap<>();

                values.put("Cliente: ", cliente.getName());

                Map<String, Object> params = new HashMap<>();
                params.put("values", values);
                params.put("title", "");

                MailDTO mail = new MailDTO();
                mail.setSubject("Proxima finalización servicio");
                mail.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(cliente.getTxtEmail())));
                mail.setTemplate("notificacion_generico.vm");
                mail.setParamsTemplate(params);

                clienteMailBusiness.sendMail(mail);
            }
        } catch (MailGosException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public void controlEmaginaTvNadal21EnviarCorreoFinalizacion(long codAbonado) throws BusinessException, RuleException {
        try {
            AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));
            ClienteCCDTO cliente = clienteCCBusiness.findById(abonado.getCliente());

            if (StringUtils.isNoneBlank(cliente.getTxtEmail())) {

                Map<String, Object> values = new HashMap<>();

                values.put("Cliente: ", cliente.getName());

                Map<String, Object> params = new HashMap<>();
                params.put("values", values);
                params.put("title", "");

                MailDTO mail = new MailDTO();
                mail.setSubject("Servicio finalizado");
                mail.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(cliente.getTxtEmail())));
                mail.setTemplate("notificacion_generico.vm");
                mail.setParamsTemplate(params);

                clienteMailBusiness.sendMail(mail);
            }
        } catch (MailGosException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private void contratarEmaginaTvNadal21EnviarCorreo(long codAbonado) throws BusinessException, RuleException {
        try {
            AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(codAbonado));
            ClienteCCDTO cliente = clienteCCBusiness.findById(abonado.getCliente());

            if (StringUtils.isNoneBlank(cliente.getTxtEmail())) {

                Map<String, Object> values = new HashMap<>();

                values.put("Cliente: ", cliente.getName());

                Map<String, Object> params = new HashMap<>();
                params.put("values", values);
                params.put("title", "");

                MailDTO mail = new MailDTO();
                mail.setSubject("Servicio contratado");
                mail.setMails(Arrays.asList(UtilsEnum.instance.tokenizer(cliente.getTxtEmail())));
                mail.setTemplate("notificacion_generico.vm");
                mail.setParamsTemplate(params);

                clienteMailBusiness.sendMail(mail);
            }
        } catch (MailGosException e) {
            logger.error(e);
        }
    }
}
