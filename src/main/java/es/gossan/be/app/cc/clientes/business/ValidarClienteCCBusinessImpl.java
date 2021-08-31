package es.gossan.be.app.cc.clientes.business;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.clientes.mapper.ClienteCCMapper;
import es.gossan.be.app.cl.business.IBlackListCLBusiness;
import es.gossan.be.app.co.cobros.business.IFormaPagoCOBusiness;
import es.gossan.be.app.it.intranet.business.IUserIntranetBusiness;
import es.gossan.be.app.st.personalizacion.validaciones.ValidarEntidades;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.GosSecurity;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.be.system.param.business.IParamGSBusiness;
import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;
import es.gossan.common.dto.app.cc.clientes.TipoIdentificacionEnum;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionEnum;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.it.intranet.UserIntranetDTO;
import es.gossan.common.dto.security.DomainDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.Constantes;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.common.utils.UtilsEnum;
import es.gossan.common.utils.security.GosPermisosEnum;
import es.gossan.common.utils.validate.EmailValidator;
import es.gossan.common.utils.validate.ValidateCCCIBAN;
import es.gossan.common.utils.validate.ValidateCIFNIF;

@Component
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
class ValidarClienteCCBusinessImpl implements ValidarClienteCCBusiness {

    private static Logger logger = Logger.getLogger(ValidarClienteCCBusinessImpl.class);

    @Autowired
    protected IUtilsMessages utilsMessages;

    @Autowired
    private ContextApp contextApp;

    @Autowired
    private GosSecurity gosSecurity;

    @Autowired
    private IParamGSBusiness paramGSBusiness;

    @Autowired
    private IFormaPagoCOBusiness formaPagoCOBusiness;

    @Autowired
    private IBlackListCLBusiness blackListCLBusiness;

    @Autowired
    private ValidarEntidades<ClienteCCDTO> validarEntidadesClientes;

    @Autowired
    private IUserIntranetBusiness userIntranetBusiness;

    @Autowired
    private ClienteCCMapper clienteCCDAO;

    @Override
    public void checkForNew(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (Boolean.TRUE.equals(dto.getModoCodigoCliente())) {
            if (dto.getId() == null || dto.getId().longValue() < 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_COD_OBLIGATORIO));
            } else {
                Integer count = null;
                try {
                    count = clienteCCDAO.existe(new ClienteCCDTO(dto.getId()));
                } catch (Exception ex) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
                }
                if (count != null && count.intValue() > 0) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_COD_OBLIGATORIO));
                }

            }

        }

        if (dto.getDomain() != null) {
            if (!gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
                GosUserDTO user = contextApp.getUser();
                boolean encontrado = false;
                for (DomainDTO d : user.getDominios()) {
                    if (d.getId().equals(dto.getDomain())) {
                        encontrado = true;
                        break;
                    }
                }
                if (!encontrado) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_DOMINIO_OBLIGATORIO));
                }
            }
        }
        checkCliente(dto);

        userIntranetBusiness.checkForNew(new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    @Override
    public void checkForUpdate(ClienteCCDTO dto, ClienteCCDTO entityOriginal) throws RuleException, BusinessException {
        if (dto.getId() == null) {
            throw new RuleException("id es obligatorio");
        }

        if (entityOriginal == null) {
            throw new RuleException("El cliente no existe");
        }

        if (!UtilsEnum.instance.equalsObject(entityOriginal.getDomain(), dto.getDomain())
                && !gosSecurity.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (!UtilsEnum.instance.equalsObject(entityOriginal.getIndFacturable(), dto.getIndFacturable())
                && !gosSecurity.tienePermiso(GosPermisosEnum.EDITAR_CLIENTE_FACTURABLE)) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        Long token = obtenerCodPassToken(dto);
        if (token == null || (token != null && token.equals(dto.getCodPassToken()))) {
            dto.setCodPassTokenSave(System.currentTimeMillis());
        } else {
            // FinalResponseParamEnum.ERROR_RECURSO_DESACTUALIZADO
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_RELOAD));
        }

        checkCliente(dto);

        userIntranetBusiness.checkForUpdate(new UserIntranetDTO(entityOriginal.getTxtUsuarioWeb()), new UserIntranetDTO(dto.getTxtUsuarioWeb()));
    }

    public void checkCliente(ClienteCCDTO dto) throws RuleException, BusinessException {

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_NOMBRE));
        }

        checkFiscalId(dto);

        checkNacionalidad(dto);

        if (dto.getCatCliente() == null || dto.getCatCliente().getId() == null || dto.getCatCliente().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CATCLIENTE));
        }

        if (dto.getCatImpositiva() == null || dto.getCatImpositiva().getId() == null || dto.getCatImpositiva().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CATIMPOSITIVA));
        }

        if (dto.getTipoImpresion() == null || dto.getTipoImpresion().getId() == null || dto.getTipoImpresion().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_TIPOIMPRESO));
        }

        if (dto.getGrpImpresion() == null || dto.getGrpImpresion().getId() == null || dto.getGrpImpresion().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_GRUPOIMPRESION, "Grupo Llamadas"));
        }

        if (dto.getCiclo() == null || dto.getCiclo().getId() == null || dto.getCiclo().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CICLO));
        }

        if (!StringUtils.isBlank(dto.getTxtEmail()) && !EmailValidator.instance.validarMail(dto.getTxtEmail())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_EMAIL_NVALID));
        }

        checkAddress(dto);

        checkPayMethod(dto);

        List<BlackListCLDTO> blackList = blackListCLBusiness.find(new BlackListCLDTO(dto.getTxtIndfiscal()));
        if (blackList != null && !blackList.isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_BLACK_LIST));
        }

        checkNumDiasVenc(dto);

        validarEntidadesClientes.validar(dto);

    }

    private void checkNumDiasVenc(ClienteCCDTO dto) throws RuleException {
        if (!StringUtils.isBlank(dto.getNumDiasvenc())) {
            int i = -1;
            try {
                i = Integer.parseInt(dto.getNumDiasvenc());
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
            if (i < 1 || i > 366) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NUM_DIAS_VENC_NVALID));
            }
        }
    }

    private void checkPayMethod(ClienteCCDTO dto) throws RuleException {

        if (dto.getFormapago() == null || dto.getFormapago().getId() == null || dto.getFormapago().getId().longValue() < 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO));
        }

        FormaPagoCODTO forma = null;
        try {
            forma = formaPagoCOBusiness.findById(dto.getFormapago());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        if (forma == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_FORMAPAGO));
        }

        if (forma.getCodN19() != null && forma.getCodN19() > 0) {
            if (!StringUtils.isBlank(dto.getTxtNumformatopago())) {
                String ccc = StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", "");

                if (!StringUtils.isBlank(ccc) && ccc.length() == 20 && ValidateCCCIBAN.instance.validarCCCC(ccc)) {
                    ccc = ValidateCCCIBAN.instance.getIBAN(ccc);
                }

                if (!ValidateCCCIBAN.instance.validarIBAN(ccc)) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_NVALID));
                } else {
                    dto.setTxtNumformatopago(ccc);
                }

            } else {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CCC_OBLIGATORIO));
            }
        }
    }

    private void checkAddress(ClienteCCDTO dto) throws RuleException {
        Set<Long> uniqueAddress = new TreeSet<Long>();

        if (dto.getDirecciones() == null || dto.getDirecciones().isEmpty()) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_FACT));
        } else {
            boolean encontradoFacturacion = false;
            boolean encontradoInstalacion = false;

            for (DireccionClienteCCDTO dir : dto.getDirecciones()) {
                checkRerquiredAddressField(dir);

                if (!encontradoFacturacion && TipoDireccionEnum.FACTURACION.getValor() == dir.getDireccion().getTipoDireccion().getId().longValue()) {
                    encontradoFacturacion = true;
                }
                if (!encontradoInstalacion && TipoDireccionEnum.INSTALACION.getValor() == dir.getDireccion().getTipoDireccion().getId().longValue()) {
                    encontradoInstalacion = true;
                }

                if (uniqueAddress.contains(dir.getDireccion().getTipoDireccion().getId())) {
                    throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_REPEAT));
                } else {
                    uniqueAddress.add(dir.getDireccion().getTipoDireccion().getId());
                }
            }

            if (!encontradoFacturacion) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_FACT));
            }

            if (!encontradoInstalacion) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR_INST));
            }
        }

        // TODO: comprobar el id de la localidad, recuperar localidad de bbdd.

    }

    private void checkRerquiredAddressField(DireccionClienteCCDTO dir) throws RuleException {
        if (dir.getDireccion() == null || dir.getDireccion().getTipoDireccion() == null || dir.getDireccion().getTipoDireccion().getId() == null
                || dir.getDireccion().getTipoDireccion().getId().longValue() <= 0 || dir.getDireccion().getLocalidad() == null
                || dir.getDireccion().getLocalidad().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_DIR));
        }
    }

    private void checkFiscalId(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getTxtIndfiscal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CIFNIF));
        }

        if (dto.getTipoIdentificador() == null || dto.getTipoIdentificador().getId() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_VALID_CIFNIF));
        }

        String deshabilitarValidacionFiscal = paramGSBusiness.obtenerValor(FinalParamGSEnum.BE_DESHABILITAR_VALIDACION_FISCAL);
        if (StringUtils.isBlank(deshabilitarValidacionFiscal)) {
            switch (TipoIdentificacionEnum.inverse(dto.getTipoIdentificador().getId().longValue())) {
                case NIF:
                    if (!ValidateCIFNIF.instance.validarNIF(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIF_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() != Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL));
                    }
                    break;
                case DNI:
                    if (!ValidateCIFNIF.instance.validarNIF(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DNI_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() != Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL));
                    }
                    break;
                case CIF:
                    if (!ValidateCIFNIF.instance.validateCIF(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_CIF_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() != Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_ESP_OBL));
                    }
                    break;
                case NIE:
                    if (!ValidateCIFNIF.instance.validarNIE(dto.getTxtIndfiscal())) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_NIE_NVALID));
                    }
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() == Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_NO_ESP_OBL));
                    }
                    break;
                case PASAPORTE:
                    if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null
                            || dto.getNacionalidad().getId() == Constantes.Direcciones.PAIS_ESP) {
                        throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PAIS_NO_ESP_OBL));
                    }
                    break;
                default:
                    // Nada que hacer
                    //
            }

            if ((dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.DNI.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.NIF.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.NIE.getValue()
                    || dto.getTipoIdentificador().getId() == TipoIdentificacionEnum.PASAPORTE.getValue())
                    && StringUtils.isBlank(dto.getTxtApellido())) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PRIMER_APELL_OBL));
            }
        }
    }

    private void checkNacionalidad(ClienteCCDTO dto) throws RuleException {

        if (dto.getNacionalidad() == null || dto.getNacionalidad().getId() == null || dto.getNacionalidad().getId().intValue() == 340) { // ESPAÑA
            if (TipoIdentificacionEnum.CIF.getValue() != dto.getTipoIdentificador().getId().longValue()
                    && TipoIdentificacionEnum.DNI.getValue() != dto.getTipoIdentificador().getId().longValue()
                    && TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() != dto.getTipoIdentificador().getId().longValue()
                    && TipoIdentificacionEnum.NIF.getValue() != dto.getTipoIdentificador().getId().longValue()) {
                // El identificador fiscal no es correcto para la nacionalidad seleccionada
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NACIONALIDAD_IDFISCAL));
            }
        } else {// extranjero
            if (TipoIdentificacionEnum.CIF.getValue() == dto.getTipoIdentificador().getId().longValue()
                    || TipoIdentificacionEnum.DNI.getValue() == dto.getTipoIdentificador().getId().longValue()
                    || TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue() == dto.getTipoIdentificador().getId().longValue()
                    || TipoIdentificacionEnum.NIF.getValue() == dto.getTipoIdentificador().getId().longValue()) {
                // El identificador fiscal no es correcto para la nacionalidad seleccionada
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_GENERICO_NACIONALIDAD_IDFISCAL));
            }
        }

    }

    private Long obtenerCodPassToken(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && dto.getId() != null) {
            try {
                dto.setListadoDominio(contextApp.getUser().getDominios());
                return clienteCCDAO.obtenerCodPassToken(dto);
            } catch (Exception e) {
                throw new BusinessException(e.getMessage(), e);
            }
        }
        return null;
    }

}
