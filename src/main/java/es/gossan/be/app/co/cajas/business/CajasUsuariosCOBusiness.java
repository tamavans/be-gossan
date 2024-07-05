package es.gossan.be.app.co.cajas.business;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cajas.mapper.CajasUsuariosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cajas.CajasUsuariosCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("cajasUsuariosCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CajasUsuariosCOBusiness extends AdapterBasicBusiness<CajasUsuariosCODTO, CajasUsuariosCOMapper> implements ICajasUsuariosCOBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 4603564271704826251L;

    @Override
    @Autowired(required = true)
    public void setDao(CajasUsuariosCOMapper cajasUsuariosCODAO) {
        super.setDao(cajasUsuariosCODAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CajasUsuariosCODTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        List<CajasUsuariosCODTO> list = null;
        CajasUsuariosCODTO filtro = null;

        if (dto.getCodCaja() == null) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_ARBOL_CAJA));
        }

        if (StringUtils.isBlank(dto.getTxtUsuario())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_ASOCIAR_USUARIOS_VALIDAR_USUARIOS));
        }

        filtro = new CajasUsuariosCODTO();
        filtro.setTxtUsuario(dto.getTxtUsuario());
        list = find(filtro);
        if (list != null && !list.isEmpty()) {
            if (list.get(0).getCodCaja().equals(dto.getCodCaja())) {
                // Valida qe el usuario ya esta asignado esa caja.
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSSINESS_CAJA_USUARIO_CO_VALIDA_USR_EXISTENTE,
                        list.get(0).getName(), dto.getTxtUsuario()));
            } else {
                // Valida un usuario por caja
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_VALIDACION_USUARIO_CAJA,
                        dto.getTxtUsuario(), list.get(0).getName()));
            }
        }

    }

}