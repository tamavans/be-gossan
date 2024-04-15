package es.gossan.be.app.cc.clientes.business;

import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.business.IClientesBIBusiness;
import es.gossan.be.app.bi.facturacion.business.IndicadorActuacion;
import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.app.cc.log.business.LogCCBusiness;
import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.app.co.cobros.business.IReferenciasRemesaCOBusiness;
import es.gossan.be.app.co.cobros.dto.CarteraUpdatePayInfoDTO;
import es.gossan.be.app.ge.data.business.IOperacionesLogGEBusiness;
import es.gossan.be.app.ge.direccion.business.ITipoCalleCCBusiness;
import es.gossan.be.app.it.avatel.atenea.CreateAteneaFactory;
import es.gossan.be.app.it.avatel.atenea.GetUpdateCustomerRequest;
import es.gossan.be.app.it.intranet.business.IUserIntranetBusiness;
import es.gossan.be.app.pr.IProvisionStatus;
import es.gossan.be.app.ra.alarmas.business.IAlarmasRABusiness;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.SystemConfig;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.GenericErrorEnum;
import es.gossan.be.error.management.IClassErrorEnum;
import es.gossan.be.mq.business.IMessageMQBusiness;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.lucene.business.IGosLuceneBusiness;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.be.system.util.FSync;
import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.PeriodosBIDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.AtributosDTO;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.GRPImpresionDTO;
import es.gossan.common.dto.app.cc.clientes.TipoCliente;
import es.gossan.common.dto.app.cc.log.LogCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;
import es.gossan.common.dto.app.ge.TipoImpresionGEDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.common.dto.app.pr.ProvisionEnum;
import es.gossan.common.dto.app.ra.alarmas.AlarmasRADTO;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.conn.ClientList;
import es.gossan.common.utils.formatters.DireccionFormatter;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.common.utils.validate.ValidateCCCIBAN;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;

@Component("clienteCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClienteCCBusiness extends AdapterBasicBusiness<ClienteCCDTO, ClienteCCMapper> implements IClienteCCBusiness {

    private static final long serialVersionUID = 7362407214554325098L;

    private static final Logger logger = Logger.getLogger(ClienteCCBusiness.class);

    private enum ClassErrorEnum implements IClassErrorEnum {

        /**
         * Description: El cliente no está en baja
         */
        ERROR_1001("1001", "El cliente no está en baja"), //

        ;

        private final String code;
        private final String description;

        private ClassErrorEnum(String code, String description) {
            this.code = code;
            this.description = description;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + description;
        }
    }

    private static final String ID = "id";

    private static final FSync<Long, ClienteCCDTO, ClienteCCDTO> modifySync = new FSync<>();

    @Autowired
    private transient ContextApp contextApp;
    @Autowired
    private transient GosSecurity gosSecurity;
    @Autowired
    private transient SystemConfig systemConfig;
    @Autowired
    private transient ValidarClienteCCBusiness validarClienteCCBusiness;
    @Autowired
    private transient ConfigureClienteCCBusiness configureClienteCCBusiness;
    @Autowired
    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    @Autowired
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    @Autowired
    private ILogCCBusiness logCCBusiness;

    @Autowired
    private IClientesBIBusiness clientesBIBusiness;
    @Autowired
    private ITipoCalleCCBusiness tipoCalleCCBusiness;
    @Autowired
    private IOperacionesLogGEBusiness operacionesLogGEBusiness;
    @Autowired
    private IParamGSBusiness paramGSBusiness;
    @Autowired
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    @Autowired
    private IAlarmasRABusiness alarmasRABusiness;
    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    @Autowired
    private transient IGosLuceneBusiness gosLuceneBusiness;

    @Autowired
    private ICarteraCOBusiness carteraCOBusiness;

    @Autowired
    private CreateAteneaFactory createAteneaFactory;
    @Autowired
    private transient IProvisionStatus provisionStatus;

    @Autowired
    private transient IUserIntranetBusiness userIntranetBusiness;
    @Autowired
    private IMessageMQBusiness messageMQBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(ClienteCCMapper clienteCCDAO) {
        super.setDao(clienteCCDAO);
    }

    @Override
    public void init() {
        // No hacemos nada
    }

    private void createMessage(ClienteCCDTO dto, Long queue) throws BusinessException, RuleException, ApiException {

        if (dto.getDomain() != null) {
            messageMQBusiness.create(new MessageMQDTO(String.format("{\"%s\": %d, \"%s\": %d}", ConstantesMQ.AttributesJSON.COD_CLIENTE, dto.getId(),
                    ConstantesMQ.AttributesJSON.DOMAIN, dto.getDomain()), new QueueMQDTO(queue)));
        } else {
            messageMQBusiness.create(
                    new MessageMQDTO(String.format("{\"%s\": %d}", ConstantesMQ.AttributesJSON.COD_CLIENTE, dto.getId()), new QueueMQDTO(queue)));
        }
    }

    @Override
    protected void securityCreate(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.ALTA_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityDelete(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityDelete(dto);
        if (!gosSecurity.tienePermiso(GosPermisosEnum.ELIMINAR_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityFindId(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityFindId(dto);
        GosUserDTO user = contextApp.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty() && dto != null && !gosSecurity.estaEnElDominio(dto.getDomain())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        checkBirthDateIsValid(dto.getFecNacimiento());

        validarClienteCCBusiness.checkForNew(dto);

        configureClienteCCBusiness.setUpForNew(dto);

    }

    private void checkBirthDateIsValid(Date birthDate) throws RuleException {
        if (birthDate != null) {
            Calendar birthDateLimit = Calendar.getInstance();
            birthDateLimit.set(1900, 1, 1);
            if (birthDate.compareTo(birthDateLimit.getTime()) < 0)
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_BIRTH_DATE));
        }
    }

    @Override
    protected void afterCreate(ClienteCCDTO dto, ClienteCCDTO created) throws RuleException, BusinessException, ApiException {

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                item.setCliente(new ClienteCCDTO(created.getId()));
                direccionClienteCCBusiness.create(item);
            }
        }

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO atrib : dto.getAtributos()) {
                atrib.setCliente(new ClienteCCDTO(created.getId()));
                clienteAtributoCCBusiness.persistir(atrib);
            }
        }

        if (dto.getCodClienteP() != null) {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(dto.getCodClienteP());
            cliente.setCodTipcliente(TipoCliente.CON_HIJOS.getValue());
            try {
                getDao().updateSubnivel(cliente);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, sql);
            }
        }

        // cliente
        createBICliente(dto);

        if (StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.GRANOLLERS.name())
                || StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.ESTABANELL.name())) {
            // En Granolles si la forma de pago del cliente es domiciliación, la referencia de la remesa se crea en la creación/edición del cliente y
            // no en el momento de la facturación
            if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0) {
                ReferenciasRemesaCODTO rrco = new ReferenciasRemesaCODTO();
                rrco.setCodCliente(dto.getId());
                rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                referenciasRemesaCOBusiness.create(rrco);
            }
        }

        if (dto.getAlarmas() != null) {
            for (AlarmasRADTO a : dto.getAlarmas()) {
                a.setCliente(new ClienteCCDTO(created.getId()));
                alarmasRABusiness.create(a);
            }
        }

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setClass(ClienteCCBusiness.class);
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.CREAR.name());
        logCCBusiness.create(logDTO);

        gosLuceneBusiness.indexarCliente(dto);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ALTA_CLIENTE);

        createMessage(dto, ConstantesMQ.Queues.CREAR_CLIENTE);

        // Creo el usuario en la intranet, lo hago en este punto para evitar inconsistencia de datos por rollback
        userIntranetBusiness.create(new UserIntranetDTO(created.getTxtUsuarioWeb()));
    }

    private void createBICliente(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        // cliente
        ClientesBIDTO bicliente = toBIDTO(dto);
        try {
            List<PeriodosBIDTO> list = null;
            list = getDao().obtenerPeriodoCliente(dto);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }

            clientesBIBusiness.create(bicliente);

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(Calendar.MONTH, +1);

            ClienteCCDTO filtro = new ClienteCCDTO();
            filtro.setCodCliente(dto.getCodCliente());
            filtro.setFecDesde(gc.getTime());
            filtro.setFecHasta(null);

            filtro.setCiclo(new CiclosBIDTO(dto.getCiclo().getId()));

            list = getDao().obtenerPeriodoCliente(filtro);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }
            clientesBIBusiness.create(bicliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private ClientesBIDTO toBIDTO(final ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        Long vNumDiasVenc;

        ClientesBIDTO cliBI = new ClientesBIDTO();
        cliBI.setCodCliente(dto.getId());
        cliBI.setAgrupacion(dto.getAgrupacion());
        cliBI.setCatCliente(dto.getCatCliente());
        cliBI.setCatImpositiva(dto.getCatImpositiva());
        cliBI.setCodClienteP(dto.getCodClienteP());
        cliBI.setCodTipcliente(dto.getCodTipcliente());
        cliBI.setNumSerie(dto.getNumSerie());

        cliBI.setCiclo(dto.getCiclo());

        cliBI.setGrpImpresion(dto.getGrpImpresion());
        cliBI.setTipoImpresion(dto.getTipoImpresion());

        cliBI.setFormapago(dto.getFormapago());
        cliBI.setTxtNumformatopago(dto.getTxtNumformatopago());
        cliBI.setIndActuacion(IndicadorActuacion.ALTA_CLIENTE.getValue());
        cliBI.setIndAlta(StringUtils.isBlank(dto.getTxtTitular()) ? 0 : 2);
        cliBI.setIndFacturable(dto.getIndFacturable());
        cliBI.setIndFacturado(0l);

        if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_NUM_DIASVENC_LIBRE) != null) {
            try {
                vNumDiasVenc = Long.parseLong(dto.getNumDiasvenc());
            } catch (java.lang.NumberFormatException e) {
                vNumDiasVenc = 1l;
            }

            if (vNumDiasVenc < 0) {
                vNumDiasVenc = -1l;
            } else if (vNumDiasVenc == 0) {
                vNumDiasVenc = 1l;
            }

            cliBI.setNumDiasvenc(vNumDiasVenc);
        } else {
            if (StringUtils.equalsIgnoreCase(dto.getNumDiasvenc(), "-1")) {
                cliBI.setNumDiasvenc(-1l);
            } else {
                cliBI.setNumDiasvenc(1l);
            }
        }

        if (dto.getDireccion() == null) {
            Optional<DireccionClienteCCDTO> direccionFacturacionCliente = dto.getDirecciones().stream().filter(direccionCliente -> direccionCliente
                    .getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()).findFirst();

            if (direccionFacturacionCliente.isPresent()) {
                dto.setDireccion(direccionFacturacionCliente.get().getDireccion());
            } else {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Cliente sin dirección de facturación");
            }
        }

        cliBI.setCodPostal(dto.getDireccion().getCodPostal());
        cliBI.setLocalidad(dto.getDireccion().getLocalidad());
        // ojo tipo calle no tiene xq venir actualizadooo buscar en bbdd y listo.
        dto.getDireccion().setTipoCalle(tipoCalleCCBusiness.findById(dto.getDireccion().getTipoCalle()));

        cliBI.setTxtCalle(StringUtils.trim(
                DireccionFormatter.generarCalle(dto.getDireccion(), utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS),
                        utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE))));

        cliBI.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        cliBI.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        cliBI.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        cliBI.setTxtIndfiscal(StringUtils.trim(dto.getTxtIndfiscal()));

        return cliBI;
    }

    @Override
    public ClienteCCDTO modify(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (cliente == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0001);

        if (cliente.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0002, ID);

        return modifySync.execute(cliente.getId(), cliente, dto -> {
            ClienteCCDTO modify;
            ClienteCCDTO original;

            try {
                original = getDao().getById(new ClienteCCDTO(dto.getId()));
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }

            securityModify(dto);
            beforeModify(dto, original);

            try {
                modify = doModify(dto, original);
            } catch (RuleException | BusinessException e) {
                throw e;
            } catch (BusinessInternalException e) {
                errOracle(e);

                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, new Exception(UtilsEnum.instance.toStringObject(dto), e));
            }

            afterModify(dto, original);

            return modify;
        });
    }

    private void beforeModify(ClienteCCDTO dto, ClienteCCDTO original) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);

        checkBirthDateIsValid(dto.getFecNacimiento());

        validarClienteCCBusiness.checkForUpdate(dto, original);

        configureClienteCCBusiness.setUpForUpdate(dto, original);
    }

    private ClienteCCDTO doModify(ClienteCCDTO dto, ClienteCCDTO clienteOriginal) throws RuleException, BusinessException, ApiException {

        dto.setUpdated(Boolean.FALSE);

        if (!clienteOriginal.equals(dto)) {
            if (clienteOriginal.getFecBaja() != null) {
                try {
                    super.doModify(dto);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
            } else {
                clienteOriginal.setFecHasta(new Date());
                try {
                    super.doModify(clienteOriginal);
                } catch (BusinessInternalException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }
                ClienteCCDTO newCliente = new ClienteCCDTO();
                try {
                    BeanUtils.copyProperties(newCliente, dto);

                    newCliente.setFecAlta(clienteOriginal.getFecAlta());
                    newCliente.setFecDesde(new Date());
                    newCliente.setFecHasta(null);
                    newCliente.setCodSec(null);
                    dto = super.doCreate(newCliente);
                } catch (BusinessInternalException | IllegalAccessException | InvocationTargetException e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                }

                // ojo con las fechas
                clientesBIBusiness.modify(toBIDTO(newCliente));

                dto.setUpdated(Boolean.TRUE);
            }
        } else {
            clientesBIBusiness.updateDir(toBIDTO(dto));
        }
        return dto;
    }

    private void afterModify(ClienteCCDTO dto, ClienteCCDTO clienteOriginal) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getId() == null || item.getDireccion().getId().longValue() == 0l) {
                    item.setCliente(new ClienteCCDTO(dto.getId()));
                    direccionClienteCCBusiness.create(item);
                } else {
                    if (item.isBorrar()) {
                        if (item.getDireccion() == null || item.getDireccion().getTipoDireccion() == null
                                || item.getDireccion().getTipoDireccion().getId() == null
                                || item.getDireccion().getTipoDireccion().getId().longValue() == 0l) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                                    new Exception("Faltan datos de la dirección para poder eliminar el registro."));
                        } else {
                            if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DIR_ERASABLE));
                            } else {
                                direccionClienteCCBusiness.delete(item);
                            }
                        }
                    } else {
                        direccionClienteCCBusiness.modify(item);
                    }
                }
            }
        }

        atributosPersistir(dto);

        atributosDelete(dto);

        cambiociclocliente(dto);

        if (StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.GRANOLLERS.name())
                || StringUtils.equalsIgnoreCase(systemConfig.value(Constantes.SystemConfig.CLIENTE_ID), ClientList.ESTABANELL.name())) {
            // En Granolles si la forma de pago del cliente es domiciliación, la referencia de la remesa se crea en la creación/edición del cliente y
            // no en el momento de la facturación
            if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0) {
                ReferenciasRemesaCODTO rrco = new ReferenciasRemesaCODTO();
                rrco.setCodCliente(dto.getId());
                rrco = referenciasRemesaCOBusiness.findById(rrco);
                if (rrco == null) {
                    rrco = new ReferenciasRemesaCODTO();
                    rrco.setCodCliente(dto.getId());
                    rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                    referenciasRemesaCOBusiness.create(rrco);
                } else {
                    if (!StringUtils.equalsIgnoreCase(dto.getTxtNumformatopago().trim(), rrco.getTxtCtaAct().trim())) {
                        rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                        referenciasRemesaCOBusiness.actualizarCuenta(rrco);
                    }
                }
            }
        }

        /*
         * Si hay cargos pendiente de cobro asociado al cliente actualizamoos el txtNumformaPago de cartega con el txtNumformaPago del cliente.
         * 
         * En gosbilling se hace en el beforeModify
         */
        if (dto.getFormapago() != null //
                && dto.getFormapago().getCodN19() != null //
                && dto.getFormapago().getCodN19() > 0 //
                && clienteOriginal.getFormapago() != null //
                && clienteOriginal.getFormapago().getCodN19() != null //
                && StringUtils.isNoneBlank(dto.getTxtNumformatopago()) //
                && StringUtils.isNotBlank(clienteOriginal.getTxtNumformatopago()) //
                && (!dto.getFormapago().getId().equals(clienteOriginal.getFormapago().getId())
                        || !dto.getTxtNumformatopago().equalsIgnoreCase(clienteOriginal.getTxtNumformatopago()))) {

            CarteraCODTO cartera = null;

            cartera = new CarteraCODTO();
            cartera.setCodCliente(clienteOriginal.getId());
            cartera.setIndFormapago(clienteOriginal.getFormapago().getId());
            cartera.setTxtNumformatopago(clienteOriginal.getTxtNumformatopago());

            carteraCOBusiness.changeFormaPago(new CarteraUpdatePayInfoDTO(cartera, dto.getFormapago()));
            carteraCOBusiness.changeIBAN(new CarteraUpdatePayInfoDTO(cartera, dto.getTxtNumformatopago()));
        }

        if (Boolean.TRUE.equals(dto.getUpdated()) && provisionStatus.isActive(ProvisionEnum.ATENEA) && esClienteAtenea(dto)
                && estanModificadosDatosAtenea(dto)) {

            comprobarAbobadosAteneaSinInstalar(dto);

            try {
                Optional<AteneaServiceFactory> ateneafactory = createAteneaFactory.getInstance(Optional.of(new DomainDTO(dto.getDomain())));
                if (!ateneafactory.isPresent())
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));
                ateneafactory.get().createCustomerService().updateCustomer(GetUpdateCustomerRequest.from.customer(dto));
            } catch (AteneaDataException adex) {
                throw new RuleException(adex.getMessage());
            }
        }

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setClass(ClienteCCBusiness.class);
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.MODIFICAR.name());
        logCCBusiness.create(logDTO);

        gosLuceneBusiness.indexarClienteModificado(dto);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.EDITAR_CLIENTE);

        createMessage(dto, ConstantesMQ.Queues.EDITAR_CLIENTE);

        if (userIntranetBusiness.isActive()) {
            try {
                userIntranetBusiness.modify(new UserIntranetDTO(clienteOriginal.getTxtUsuarioWeb()), new UserIntranetDTO(dto.getTxtUsuarioWeb()));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }

    }

    public boolean esClienteAtenea(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos del cliente");
        }

        try {
            return getDao().tieneAbonadosAtenea(new ClienteCCDTO(dto.getId())) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    private void comprobarAbobadosAteneaSinInstalar(ClienteCCDTO dto) throws BusinessException, RuleException {

        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos del cliente");
        }

        List<String> listTxtTerminal = null;
        try {
            listTxtTerminal = getDao().tieneAbonadosAteneaSinInstalar(new ClienteCCDTO(dto.getId()));
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        if (listTxtTerminal != null && !listTxtTerminal.isEmpty()) {
            StringBuilder sbuild = new StringBuilder();
            for (String terminal : listTxtTerminal) {
                sbuild.append(",").append(terminal);
            }
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_ATENEA_ABONADO_SIN_INSTALAR, sbuild.substring(1)));
        }
    }

    private boolean estanModificadosDatosAtenea(ClienteCCDTO dto) throws BusinessException {
        try {
            ClienteCCDTO entity = getDao().versionAnteriorCliente(new ClienteCCDTO(dto.getId()));
            return !StringUtils.equals(dto.getTxtNombre(), entity.getTxtNombre()) //
                    || !StringUtils.equals(dto.getTxtApellido(), entity.getTxtApellido()) //
                    || !StringUtils.equals(dto.getTxtLastApellido(), entity.getTxtLastApellido()) //
                    || !StringUtils.equals(dto.getTxtIndfiscal(), entity.getTxtIndfiscal()) //
                    || !UtilsEnum.instance.equalsBASICDTO(dto.getNacionalidad(), entity.getNacionalidad()) //
                    || !UtilsEnum.instance.equalsBASICDTO(dto.getTipoIdentificador(), entity.getTipoIdentificador()); //
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

    }

    @Override
    protected void afterFindById(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterFindById(dto);

        if (dto != null && dto.getId() != null) {
            dto.setDirecciones(direccionClienteCCBusiness.find(new DireccionClienteCCDTO(dto, null)));
            dto.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO().setClienteObject(dto)));
        }
    }

    @Override
    protected void afterFind(List<ClienteCCDTO> list, ClienteCCDTO dto) throws RuleException, BusinessException {
        super.afterFind(list, dto);

        if (dto.isRecuperarAtributos() || dto.isRecuperarPaquete()) {
            for (ClienteCCDTO c : list) {
                if (dto.isRecuperarAtributos())
                    c.setAtributos(clienteAtributoCCBusiness.obtenerAtributosCliente(new ClienteAtributoCCDTO().setClienteObject(c)));
                if (dto.isRecuperarPaquete())
                    c.setAbonados(obtenerAbonadosPaquetesBuscador(c));
            }
        }
    }

    @Override
    protected ClienteCCDTO beforeFind(ClienteCCDTO dto) throws RuleException, BusinessException {
        GosUserDTO gu = contextApp.getUser();
        if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
            dto.setListadoDominio(gu.getDominios());
        }

        return dto;
    }

    @Override
    protected void afterDelete(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterDelete(dto);

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.ELIMINAR.name());
        logDTO.setClass(ClienteCCBusiness.class);
        logCCBusiness.create(logDTO);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ELIMINAR_CLIENTE);

        // Elimino el usuario de la intranet, lo hago en este punto para evitar inconsistencia de datos por rollback
        userIntranetBusiness.delete(new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long siguienteCliente(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parámetros");
        }
        try {
            ClienteCCDTO clienteTemp = new ClienteCCDTO();

            BeanUtils.copyProperties(clienteTemp, dto);

            clienteTemp.setListadoDominio(contextApp.getUser().getDominios());

            return getDao().siguienteCliente(clienteTemp);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long anteriorCliente(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan Parámetros");
        }
        try {
            ClienteCCDTO clienteTemp = new ClienteCCDTO();

            BeanUtils.copyProperties(clienteTemp, dto);

            clienteTemp.setListadoDominio(contextApp.getUser().getDominios());

            return getDao().anteriorCliente(clienteTemp);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> obtenerHistoricoCliente(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> list = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            list = getDao().obtenerHistoricoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> obtenerJerarquiaTotal(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> padres = null;
        List<ClienteCCDTO> hijos = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }

        try {
            padres = getDao().obtenerPadres(dto);
            hijos = getDao().obtenerHijos(dto);
            if (hijos != null && !hijos.isEmpty()) {
                hijos.remove(0); // borramos el primer nodo que será el propio nodo seleccionado, ya lo tenemos en padres
                if (padres != null) {
                    padres.addAll(hijos);
                } else {
                    padres = hijos;
                }
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
        return padres;
    }

    @Override
    public List<ClienteCCDTO> obtenerHijos(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> hijos = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            hijos = getDao().obtenerHijos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex.getMessage());
        }
        return hijos;
    }

    @Override
    protected void beforeDelete(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        if (dto.getId() == null || dto.getId().intValue() < 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }

        Long total = 1l;
        try {
            total = getDao().comprobarLlamadasAntesDeBorrar(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        if (total != null && total.longValue() > 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_ELIMINAR_CLIENTE_LLAMADAS));
        }
        // limpiamos de bbdd todas las relaciones
        try {
            getDao().deleteIncidenciasPasos(dto);
            getDao().deleteIncidencias(dto);

            getDao().deleteBIAbonadoServicio(dto);
            getDao().deleteBIAbonado(dto);
            getDao().deleteCargos(dto);
            getDao().deleteAbonos(dto);
            getDao().deleteClientesDelegados(dto);
            getDao().deleteClientesDescuentos(dto);
            getDao().deleteFactura(dto);
            getDao().deleteFacturaSimulacion(dto);

            getDao().deleteBIClientes(dto);
            getDao().deleteAbonadoArticulo(dto);
            getDao().deleteAbonadoOBS(dto);
            getDao().deleteAbonadoServicio(dto);
            getDao().deleteAbonadoDescTarif(dto);
            getDao().deleteAbonadoConsumoMinimo(dto);
            getDao().updateStocksAtributos4Del(dto);
            getDao().deleteAbonado(dto);

            getDao().deleteDireccion(dto);
            getDao().deleteDireccionCliente(dto);
            getDao().deleteClienteAtributo(dto);

            getDao().deleteCartera(dto);
            getDao().deleteCancelado(dto);
            getDao().deleteIntroCartera(dto);

            getDao().deleteOrdenLista(dto);
            getDao().deleteOrdenes(dto);

            getDao().deleteRefRemesa(dto);

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * @param dto
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>id</li>
     *            </ul>
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void bajaLogicaCliente(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.BAJA_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0002, ID);

        try {

            dto.setFecBaja(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setCodPassTokenSave(System.currentTimeMillis());
            if (dto.getCodClienteP() != null) {
                getDao().updatePadreBajaLogica(dto);
            }
            getDao().updateBajaLogica(dto);

            LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
            logDTO.setClass(ClienteCCBusiness.class);
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.BAJA_LOGICA.name());
            logCCBusiness.create(logDTO);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.BAJA_CLIENTE);
    }

    /**
     * @param dto
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>id</li>
     *            </ul>
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void rehabilitarClienteEnBaja(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {

        if (!gosSecurity.tienePermiso(GosPermisosEnum.REHABILITAR_CLIENTE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0001);

        if (dto.getId() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0002, ID);

        dto = findById(new ClienteCCDTO(dto.getId()));

        if (dto == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, GenericErrorEnum.ERROR_0004, ID);

        if (dto.getFecBaja() == null)
            throw new ApiException(ClassIdEnum.CLASS_0005, ClassErrorEnum.ERROR_1001);

        try {
            if (dto.getCodClienteP() != null) {
                getDao().updatePadreRehabilitar(dto);
            }

            dto.setFecBaja(null);
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setFecHasta(null);
            dto.setCodSec(dto.getCodSec() + 1); // el insert ya lo calcula, actualizamos el objeto para que esté sinc con la bbdd.
            dto.setCodPassTokenSave(System.currentTimeMillis());

            FormaPagoCODTO fpago = formaPagoCOBusiness.findById(dto.getFormapago());
            if (!StringUtils.isBlank(dto.getTxtNumformatopago()) && fpago != null && fpago.getCodN19() != null && fpago.getCodN19() > 0) {
                String ccc = StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", "");

                if (ValidateCCCIBAN.instance.validarCCCC(ccc)) {
                    dto.setTxtNumformatopago(ValidateCCCIBAN.instance.getIBAN(ccc));
                }
            }

            getDao().save(dto);
            clientesBIBusiness.modify(toBIDTO(dto));

            LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
            logDTO.setClass(ClienteCCBusiness.class);
            logDTO.setTxtOperacion(ILogCCBusiness.OPERACION.REHABILITAR.name());
            logCCBusiness.create(logDTO);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.REHABILITAR_CLIENTE);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> threadFind(ClienteCCDTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT, "Faltan parámetros");
        try {
            return this.doFind(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Boolean nombreUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtNombre()) || StringUtils.isBlank(dto.getTxtApellido())
                || StringUtils.isBlank(dto.getTxtLastApellido())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            Long count = getDao().nombreUnico(dto);
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean validarCodigo(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null || dto.getId().longValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_CLIENTE_COD_NO_VALIDO));
        }

        Integer total = null;
        try {
            total = getDao().existe(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Error al comprobar si existe el cliente");
        }

        return total == null || total.intValue() == 0;

    }

    private void cambiociclocliente(ClienteCCDTO cliente) throws BusinessException {
        try {

            if (cliente.isCicloModificado()) {
                getDao().updateCambioCicloCCAbonado(cliente);
                getDao().updateCambioCicloBIAbonado(cliente);
                getDao().updateCambioCicloRAAcumulado(cliente);
                getDao().updateCambioCicloRALlamada(cliente);
                getDao().updateCambioCicloBICargos(cliente);
                getDao().updateCambioCicloCCCliente(cliente);
                getDao().updateCambioCicloBICliente(cliente);
                getDao().updateCambioCicloRAAlarmas(cliente);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarNombreUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNombre())) {
            try {
                return getDao().buscarNombreUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarTelefono1Unico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumtelf1())) {
            try {
                return getDao().buscarTelefono1Unico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarTelefono2Unico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumtelf2())) {
            try {
                return getDao().buscarTelefono2Unico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarDNIUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtIndfiscal())) {
            try {
                return getDao().buscarDNIUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarCCCUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            try {
                return getDao().buscarCCCUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarMAILUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtEmail())) {
            try {
                return getDao().buscarMAILUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarReferenciasSEPA(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            getDao().eliminarReferenciasSEPA(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> obtenerClientesHijos(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodClienteP() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            return getDao().obtenerClientesHijos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void comprobarDominio(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }

        GosUserDTO user = contextApp.getUser();
        if (user.getDominiosComoMapa() != null && !user.getDominiosComoMapa().isEmpty()) {
            Long domain = null;
            try {
                domain = getDao().comprobarDominio(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
            }

            if (domain == null || !user.getDominiosComoMapa().containsKey(domain))
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean perteneceAUnaJerarquia(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            Long count = getDao().perteneceAUnaJerarquia(cliente);
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deshacerJerarquia(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            getDao().deshacerJerarquiaNodo(cliente);
            getDao().deshacerJerarquiaHijos(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> existeClientePotencial(ClienteCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos");
        }
        try {
            return getDao().existeClientePotencial(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> existeDireccionClientePotencial(ClienteCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan datos");
        }
        try {
            return getDao().existeDireccionClientePotencial(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void altaClientePotencial(ClienteCCDTO dto) throws BusinessException, RuleException, ApiException {
        List<ClienteAtributoCCDTO> vClienteAtributos;

        ParamGSDTO param = null;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_CLIENTE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCatCliente(new CATClienteDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_GRP_IMPRESION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setGrpImpresion(new GRPImpresionDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_FORMA_PAGO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setFormapago(new FormaPagoCODTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_IMPOSTIVA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCatImpositiva(new CatImpositivaBIDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_IMPRESION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setTipoImpresion(new TipoImpresionGEDTO(Long.parseLong(param.getValor()), null));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CICLO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCiclo(new CiclosBIDTO(Long.parseLong(param.getValor())));
        }

        dto.setCodTipcliente(TipoCliente.SIN_HIJOS.getValue());
        dto.setNumDiasvenc("1");
        dto.setFecAlta(new Date());
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));

        dto.setIndFacturable(1);

        dto.setDirecciones(new ArrayList<>());
        dto.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValor(), null));
        dto.getDirecciones().add(new DireccionClienteCCDTO(dto, dto.getDireccion()));
        dto.setDireccion(UtilsEnum.instance.clone(dto.getDireccion()));
        dto.getDireccion().setId(null);
        dto.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValor(), null));
        dto.getDirecciones().add(new DireccionClienteCCDTO(dto, dto.getDireccion()));
        dto.setCodSec(null);
        /*
         * Establezco el atríbuto para indicar que es un cliente potencial
         */
        vClienteAtributos = new ArrayList<>();
        vClienteAtributos
                .add(new ClienteAtributoCCDTO(dto.getCodCliente(), dto.getCodSec(), Constantes.Atributos.CLIENTE_POTENCIAL, (long) 1, "Si", null));
        vClienteAtributos
                .add(new ClienteAtributoCCDTO(dto.getCodCliente(), dto.getCodSec(), Constantes.Atributos.COMERCIAL_CLIENTE, (long) 1, "", null));

        dto.setAtributos(vClienteAtributos);

        create(dto);

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ClienteCCDTO clienteBasicoPorID(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        try {

            return getDao().clienteBasicoPorID(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Boolean clienteConPaqueteSeleccionado(ClienteCCDTO dto) throws BusinessException {
        Long count = null;
        if (dto == null || dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        try {

            count = getDao().clienteConPaqueteSeleccionado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
        return count != null && count.longValue() > 0;
    }

    /**
     * @deprecated Use {@link ClienteCCBusiness#findLocale(ClienteCCDTO)}
     */
    @Deprecated(since = "2024-04-12", forRemoval = true)
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public String obtenerLocale(ClienteCCDTO cliente) {
        Locale locale = findLocale(cliente, null);

        return locale == null ? "" : "_" + locale.toString();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Locale findLocale(ClienteCCDTO cliente) {
        return findLocale(cliente, null);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Locale findLocale(ClienteCCDTO cliente, Locale localeDefault) {
        try {
            ParamGSDTO vParam = null;
            String[] vLanguageCountry = null;
            ClienteAtributoCCDTO vClienteAtributo = null;
            List<ClienteAtributoCCDTO> vClienteAtributos = null;

            if (cliente != null) {
                vClienteAtributo = new ClienteAtributoCCDTO();
                vClienteAtributo.setCliente(cliente);
                vClienteAtributo.setAtributo(new AtributosDTO(Constantes.Atributos.LOCALE_CLIENTE));
                vClienteAtributos = clienteAtributoCCBusiness.find(vClienteAtributo);

                if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
                    vLanguageCountry = StringUtils.split(vClienteAtributos.get(0).getValue(), "_");
                } else {
                    vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

                    if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                        vLanguageCountry = StringUtils.split(vParam.getValor(), "_");
                    }
                }
            }

            if (vLanguageCountry != null && vLanguageCountry.length == 2) {
                return new Locale(vLanguageCountry[0], vLanguageCountry[1]);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return localeDefault;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadosCCDTO> obtenerAbonadosPaquetesBuscador(ClienteCCDTO cliente) throws BusinessException {
        List<AbonadosCCDTO> abonados = new ArrayList<>();
        try {
            List<String> paquetes = getDao().obtenerAbonadosPaquetesBuscador(cliente);
            if (paquetes != null) {
                AbonadosCCDTO ab = null;
                for (String p : paquetes) {
                    ab = new AbonadosCCDTO();
                    ab.setPaquete(new PaquetesMKDTO());
                    ab.getPaquete().setName(p);
                    abonados.add(ab);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }

        return abonados;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ClienteCCDTO obtenerClienteMail(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerClienteMail(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerCategoriaImpostiva(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerCategoriaImpostiva(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerZonaImpostiva(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerZonaImpostiva(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> buscarClienteIPD(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || StringUtils.isBlank(cliente.getTxtIndfiscal()))
            return Collections.emptyList();
        try {
            return getDao().buscarClienteIPD(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    public boolean esClientePotencial(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {

        if (cliente == null || cliente.getId() == null)
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id"));

        List<ClienteAtributoCCDTO> atributos = clienteAtributoCCBusiness
                .find(new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.Atributos.CLIENTE_POTENCIAL)));

        if (atributos != null && !atributos.isEmpty()) {

            ClienteAtributoCCDTO atributoClientePotencial = atributos.get(0);

            for (String afirmacion : Constantes.Values.CONFIRMACION_POSITIVA) {
                if (StringUtils.equalsIgnoreCase(afirmacion, atributoClientePotencial.getValue()))
                    return true;
            }
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> findBasic(ClienteCCDTO cliente) throws BusinessException {
        GosUserDTO gu = contextApp.getUser();
        if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
            cliente.setListadoDominio(gu.getDominios());
        }

        try {
            return getDao().findBasic(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Optional<DomainDTO> obtenerDominio(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parámetros");
        }
        try {
            Long domainId = getDao().obtenerDominio(cliente);
            if (domainId != null) {
                DomainDTO domain = new DomainDTO();
                domain.setId(domainId);
                return Optional.of(domain);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
        return Optional.empty();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long minCliente() throws BusinessException {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();

            GosUserDTO gu = contextApp.getUser();
            if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
                cliente.setListadoDominio(gu.getDominios());
            }

            return getDao().minCliente(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long maxCliente() throws BusinessException {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();

            GosUserDTO gu = contextApp.getUser();
            if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
                cliente.setListadoDominio(gu.getDominios());
            }

            return getDao().maxCliente(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
        }
    }

    private void atributosDelete(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (cliente.getAtributosEliminar() != null && !cliente.getAtributosEliminar().isEmpty()) {

            for (ClienteAtributoCCDTO clienteAtributoLoop : cliente.getAtributosEliminar()) {
                clienteAtributoLoop.setCliente(new ClienteCCDTO(cliente.getId()));
                clienteAtributoCCBusiness.delete(clienteAtributoLoop);
            }
        }
    }

    private void atributosPersistir(ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException {
        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {

            ClienteAtributoCCDTO clienteAtributo = new ClienteAtributoCCDTO();
            clienteAtributo.setCliente(new ClienteCCDTO(cliente.getId()));

            List<ClienteAtributoCCDTO> listClienteAtributoOriginal = clienteAtributoCCBusiness.obtenerAtributosCliente(clienteAtributo);

            for (ClienteAtributoCCDTO clienteAtributoLoop : cliente.getAtributos()) {

                // comprobamos que no se genere registros historicos inutiles.
                if (clienteAtributoLoop.getAtributo().getHistorico() != null //
                        && clienteAtributoLoop.getAtributo().getHistorico().equals(1) //
                        && listClienteAtributoOriginal != null && !listClienteAtributoOriginal.isEmpty()) {

                    clienteAtributo = null;

                    for (ClienteAtributoCCDTO clienteAtributoOriginalLoop : listClienteAtributoOriginal) {

                        if (clienteAtributoOriginalLoop.getAtributo().getId().equals(clienteAtributoLoop.getAtributo().getId())) {
                            clienteAtributo = clienteAtributoOriginalLoop;
                            break;
                        }
                    }

                    // Si ya existe en bbdd sólo modificamos si han cambiado sus valores.
                    if (clienteAtributo != null) {

                        if (!StringUtils.equals(clienteAtributo.getValue(), clienteAtributoLoop.getValue())
                                || (clienteAtributo.getFecValor() != null && !clienteAtributo.getFecValor().equals(clienteAtributoLoop.getFecValor()))
                                || clienteAtributo.getFecValor() == null && clienteAtributoLoop.getFecValor() != null) {

                            clienteAtributoLoop.setCliente(new ClienteCCDTO(cliente.getId()));
                            clienteAtributoCCBusiness.persistir(clienteAtributoLoop);
                        }
                    } else {
                        clienteAtributoLoop.setCliente(new ClienteCCDTO(cliente.getId()));
                        clienteAtributoCCBusiness.persistir(clienteAtributoLoop);
                    }
                } else {
                    clienteAtributoLoop.setCliente(new ClienteCCDTO(cliente.getId()));
                    clienteAtributoCCBusiness.persistir(clienteAtributoLoop);
                }
            }
        }
    }
}
