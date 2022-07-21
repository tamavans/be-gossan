package es.gossan.be.app.cc.atributos.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.atributos.mapper.CATClienteMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("catClienteBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CATClienteBusiness extends AdapterBasicBusiness<CATClienteDTO, CATClienteMapper> implements ICATClienteBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1821514253776108282L;

    @Override
    @Autowired(required = true)
    public void setDao(CATClienteMapper catClienteMapper) {
        super.setDao(catClienteMapper);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CATClienteDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        validateCATCliente(dto);
    }

    @Override
    protected void beforeModify(CATClienteDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        validateCATCliente(dto);
    }

    private void validateCATCliente(CATClienteDTO dto) throws RuleException, BusinessException {
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_NAME));
        }

        if (dto.getOrder() != null && dto.getOrder().intValue() <= 0) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_DEFULT));
        }

        try {
            if (getDao().exists(dto) > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CAT_CLIENTE_VAL_EXISTS));
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws BusinessException {
        if (criteria == null || criteria.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            return getDao().obtenerCatCliente(criteria);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws BusinessException {
        if (numFactInterno == null) {
            return null;
        }
        try {
            return getDao().obtenerCatClientePorNumFactInterno(numFactInterno);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}
