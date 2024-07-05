package es.gossan.be.app.ge.direccion.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.CallCallesCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ge.direccion.CallCallesCCDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("callCallesCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CallCallesCCBusiness extends AdapterBasicBusiness<CallCallesCCDTO, CallCallesCCMapper> implements ICallCallesCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 818917199501383871L;

    @Override
    @Autowired(required = true)
    public void setDao(CallCallesCCMapper callCallesCCDAO) {
        super.setDao(callCallesCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CallCallesCCDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CALL_CALLES_VAL_NAME));
        }

        try {
            Long value = getDao().nombreUnico(dto);
            if (value != null && value.longValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_CALL_CALLES_VAL_NAME_UNICO));
            }
        } catch (SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }
}