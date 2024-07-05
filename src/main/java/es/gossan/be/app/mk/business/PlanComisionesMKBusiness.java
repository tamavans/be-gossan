package es.gossan.be.app.mk.business;

import java.sql.SQLException;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PlanComisionesMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.PlanComisionesMKDTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;

@Component("planComisionesMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlanComisionesMKBusiness extends AdapterBasicBusiness<PlanComisionesMKDTO, PlanComisionesMKMapper> implements IPlanComisionesMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -4056055677935728854L;

    @Override
    @Autowired(required = true)
    public void setDao(PlanComisionesMKMapper planComisionesMKDAO) {
        super.setDao(planComisionesMKDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(PlanComisionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PLAN_COM_NOMBRE_OBL));
        }
    }

    @Override
    protected void beforeModify(PlanComisionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        if (StringUtils.isBlank(dto.getName())) {
            throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PLAN_COM_NOMBRE_OBL));
        }
    }

    @Override
    protected void beforeDelete(PlanComisionesMKDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        try {
            Integer count = super.getDao().enUso(dto);
            if (count != null && count.intValue() > 0) {
                throw new RuleException(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_PLAN_DEL_IN_USE));
            }
        } catch (GossanMapperException | SQLException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}