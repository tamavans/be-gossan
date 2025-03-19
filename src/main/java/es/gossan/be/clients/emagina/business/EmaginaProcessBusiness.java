package es.gossan.be.clients.emagina.business;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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

import es.gossan.be.clients.emagina.dto.RecepcionConfirmacionContrato;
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
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.kernel.app.cc.abonados.business.IAbonadoAtributoCCBusiness;
import es.gossan.kernel.app.cc.abonados.business.IAbonadosCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteAtributoCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IDireccionClienteCCBusiness;
import es.gossan.kernel.app.cc.clientes.business.IGestionDocumentalCCBusiness;
import es.gossan.kernel.app.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.it.tvup.ITVPlusBusiness;
import es.gossan.kernel.lang.FinalKeyPropertiesEnum;
import es.gossan.kernel.system.param.business.IParamGSBusiness;

@Component("emaginaProcessBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EmaginaProcessBusiness implements IEmaginaProcessBusiness {

    private static final Logger logger = LoggerFactory.getLogger(EmaginaProcessBusiness.class);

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

    public void confirmarContrato(RecepcionConfirmacionContrato dto) throws RuleException, BusinessException, ApiException {

        GestionDocumentalCCDTO documento = gestionDocumentalCCBusiness.findById(new GestionDocumentalCCDTO(dto.getIdDocumento()));
        if (documento != null) {

            if (CONF_CONTRATO_ESTADO.equalsIgnoreCase(dto.getEstado())) {
                ClienteCCDTO cliente = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(documento.getCodCliente()));
                Locale locale = clienteCCBusiness.findLocale(cliente);

                String localeStr = locale == null ? "" : "_" + locale.toString();

                documento.setBinFichero(Base64.getDecoder().decode(dto.getCertificado()));
                documento.setDescription("Estado: " + dto.getEstado());
                documento.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValue());
                gestionDocumentalCCBusiness.modify(documento);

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
                                .setTipoObject("VENTA_CONFIRMADA").setIndEstadoObject(EstadosDocumentoEnum.PDTE_DOCUMENTO.getValue()));
                if (list != null && !list.isEmpty()) {
                    documento = list.get(0);

                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GS_GRANOLLERS_VENTAS_NOMBRE_ADJUNTO.getKey() + localeStr);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        documento.setName(param.getValor());
                    } else {
                        documento.setName("Contracte");
                    }
                    documento.setIndEstado(EstadosDocumentoEnum.ACTIVO.getValue());
                    gestionDocumentalCCBusiness.modify(documento);
                }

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

    public void instalacionTVUP(Long codCliente) throws RuleException, BusinessException, ApiException {

        ClienteCCDTO basic = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(codCliente));

        if (basic == null || basic.getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));

        AbonadosCCDTO abonado = new AbonadosCCDTO();
        abonado.setCliente(basic);
        abonado.setPaquete(new PaquetesMKDTO(Constantes.Packages.Emagina.EMAGINA_TV_UP));

        List<AbonadosCCDTO> list = abonadosCCBusiness.find(abonado);

        if (list == null || list.isEmpty()) {
            // configuración de abonado
            abonado.setTxtTerminal("TVUP " + basic.getId());
            abonado.setFecInstalacion(new Date());
            abonado.setFechaOperacion(new Date());
            List<DireccionClienteCCDTO> direcciones = direccionClienteCCBusiness.find(new DireccionClienteCCDTO(basic,
                    new DireccionCCDTO().setTipoDireccionObject(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValue()))));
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
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, FinalParamGSEnum.EMAGINA_TVPLUS_PLAN_FREE.name() + " null");
            }
            dto.setPlan(p.getValor());
            dto.setUsername(StringUtils.substringAfterLast(UUID.randomUUID().toString(), "-"));

            dto = tvplusBusiness.createUser(dto);
            AbonadoAtributoCCDTO atributo = new AbonadoAtributoCCDTO(
                    new AbonadosCCDTO(abonado.getId()).setClienteObject(new ClienteCCDTO(basic.getId())));
            atributo.setAtributo(new AtributosDTO(Constantes.Atributos.TV_PLUS_ID));
            atributo.setName(dto.getId());
            abonadoAtributoCCBusiness.create(atributo);

        } else {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EMAGINA_TVUP_ALTA));
        }

    }
}
