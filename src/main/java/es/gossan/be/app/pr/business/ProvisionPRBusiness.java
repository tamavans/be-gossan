package es.gossan.be.app.pr.business;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.ProvisionPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.ProvisionPRDTO;

@Component("provisionPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProvisionPRBusiness extends AdapterBasicBusiness<ProvisionPRDTO, ProvisionPRMapper> implements IProvisionPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 7461166505803585470L;

    @Override
    @Autowired(required = true)
    public void setDao(ProvisionPRMapper provisionPRDAO) {
        super.setDao(provisionPRDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(ProvisionPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setBoolProvision(0);
        dto.setFecProvision(new Date());
    }
}