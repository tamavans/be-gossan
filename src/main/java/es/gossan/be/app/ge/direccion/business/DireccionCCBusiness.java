package es.gossan.be.app.ge.direccion.business;

import java.text.DecimalFormat;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.DireccionCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.CodigoPostalGEDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.UtilsEnum;

@Component("direccionCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DireccionCCBusiness extends AdapterBasicBusiness<DireccionCCDTO, DireccionCCMapper> implements IDireccionCCBusiness {
    private static final String END_TOKEN_CALLE = ",";
    /**
     * 
     */
    private static final long serialVersionUID = -8834736851704718989L;

    @Autowired
    private ICodigoPostalGEBusiness codigoPostalGEBusiness;

    @Autowired
    private ILocalidadGEBusiness localidadGEBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(DireccionCCMapper direccionCCDAO) {
        super.setDao(direccionCCDAO);
    }

    @Override
    public void init() {
    }

    // Si el código postal no exixte lo damos de alta para tenerlo disponible en un futuro
    private void createCodigoPostal(DireccionCCDTO dto) throws BusinessException, RuleException {
        CodigoPostalGEDTO codigoPostal = new CodigoPostalGEDTO();

        codigoPostal.setCodPostal(dto.getCodPostal());
        codigoPostal.setLocalidadGEDTO(dto.getLocalidad());

        List<CodigoPostalGEDTO> list = codigoPostalGEBusiness.find(codigoPostal);

        if (list == null || list.isEmpty()) {
            codigoPostalGEBusiness.create(codigoPostal);
        }
    }

    @Override
    protected void beforeCreate(DireccionCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validarObligatorios(dto);

        validarOtros(dto);

        formatearDir(dto);
    }

    @Override
    protected void beforeModify(DireccionCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        validarObligatorios(dto);

        validarOtros(dto);

        formatearDir(dto);
    }

    /**
     * @param dto
     */
    private void formatearDir(DireccionCCDTO dto) {
        // Dirección: CENCERREROS, 002 2º D
        String result = "";
        String auxToken = ""; // prefijo al valor numero, bloque, escalera, planta, puerta.

        if (!StringUtils.isBlank(dto.getTxtCalle())) {
            result += dto.getTxtCalle().trim() + END_TOKEN_CALLE;
        }

        if (!StringUtils.isBlank(dto.getTxtNumero()) && !StringUtils.equalsIgnoreCase(dto.getTxtNumero(), "0")) {
            DecimalFormat df = new DecimalFormat("000");
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_NUM);

            if (StringUtils.equalsIgnoreCase(DireccionCCDTO.SNUM, dto.getTxtNumero() != null ? dto.getTxtNumero().trim() : "")) {
                result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : "") + dto.getTxtNumero();
            } else {
                try {
                    result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : " ") + df.format(Integer.parseInt(dto.getTxtNumero().trim()));
                } catch (Exception ex) {
                    result += (!StringUtils.isBlank(auxToken) ? " " + auxToken + " " : " ") + dto.getTxtNumero().trim();
                }
            }
        }

        if (!StringUtils.isBlank(dto.getTxtLetra())) {
            result += " " + dto.getTxtLetra().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtBloque()) && !StringUtils.equalsIgnoreCase(dto.getTxtBloque(), "0")) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_BLQ);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtBloque().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtEscalera()) && !StringUtils.equalsIgnoreCase(dto.getTxtEscalera(), "0")) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_ESC);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtEscalera().trim();
        }

        if (!StringUtils.isBlank(dto.getTxtPlanta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPlanta(), "0")) {
            result += " " + dto.getTxtPlanta();
            String plantaToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PIS);
            if (!StringUtils.isBlank(plantaToken) && StringUtils.indexOf(dto.getTxtPlanta(), plantaToken) < 0) {
                result += plantaToken;
            }
        }

        if (!StringUtils.isBlank(dto.getTxtPuerta()) && !StringUtils.equalsIgnoreCase(dto.getTxtPuerta(), "0")) {
            auxToken = utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_DIRECCION_CC_ABREV_PUE);
            result += " " + (!StringUtils.isBlank(auxToken) ? auxToken + " " : "") + dto.getTxtPuerta().trim();
        }

        if (!StringUtils.isBlank(result)
                && StringUtils.equalsIgnoreCase(result.substring(result.length() - END_TOKEN_CALLE.length()), END_TOKEN_CALLE)) {
            result = result.substring(0, result.length() - END_TOKEN_CALLE.length());
        }

        dto.setTxtFormatoCalle(result);
    }

    @Override
    public DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null || cliente.getTipoDireccion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }

        try {
            return getDao().obtenerDireccionCliente(cliente);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), new Exception(UtilsEnum.instance.toStringObject(cliente), ex));
        }
    }

    @Override
    protected void afterCreate(DireccionCCDTO dto, DireccionCCDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        createCodigoPostal(dto);
    }

    @Override
    protected void afterModify(DireccionCCDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        createCodigoPostal(dto);
    }

    private void validarObligatorios(DireccionCCDTO dto) throws RuleException, BusinessException {
        if (dto.getTipoDireccion() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.tipoDireccion"));
        }

        if (dto.getTipoDireccion().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.tipoDireccion.id"));
        }

        if (dto.getTipoCalle() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.tipoCalle"));
        }

        if (dto.getTipoCalle().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.tipoCalle.id"));
        }

        if (StringUtils.isBlank(dto.getTxtCalle())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.txtCalle"));
        }

        if (dto.getLocalidad() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.localidad"));
        }

        if (dto.getLocalidad().getId() == null) {
            throw new RuleException(
                    utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.localidad.id"));
        }

        if (StringUtils.isBlank(dto.getCodPostal())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DireccionCCDTO.codPostal"));
        }
    }

    private void validarOtros(DireccionCCDTO dto) throws RuleException, BusinessException {
        dto.setCodPostal(StringUtils.trim(dto.getCodPostal()));
        for (int i = dto.getCodPostal().length(); i < 5; i++) {
            dto.setCodPostal("0" + dto.getCodPostal());
        }

        try {
            dto.setLocalidad(localidadGEBusiness.findById(dto.getLocalidad()));
        } catch (RuleException e) {
            if (e.getMessage().equals(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO))) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_TOWN_VAL_NOT_EXISTS));
            } else {
                throw e;
            }
        }
    }
}