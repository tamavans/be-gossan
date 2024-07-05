package es.gossan.be.app.ra.alarmas.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.alarmas.mapper.ProvisionRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.alarmas.ProvisionRADTO;

@Component("provisionRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ProvisionRABusiness extends AdapterBasicBusiness<ProvisionRADTO, ProvisionRAMapper> implements IProvisionRABusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 8421700637227845086L;

    @Override
    @Autowired(required = true)
    public void setDao(ProvisionRAMapper provisionRADAO) {
        super.setDao(provisionRADAO);
    }

    @Override
    public void init() {
    }

}