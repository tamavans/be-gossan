package es.gossan.be.app.pr.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.MikrokitConnPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.pr.MikrokitConnPRDTO;

@Component("mikrokitConnPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MikrokitConnPRBusiness extends AdapterBasicBusiness<MikrokitConnPRDTO, MikrokitConnPRMapper> implements IMikrokitConnPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 653910178420418681L;

    @Override
    @Autowired(required = true)
    public void setDao(MikrokitConnPRMapper mikrokitConnPRDAO) {
        super.setDao(mikrokitConnPRDAO);
    }

    @Override
    public void init() {
    }

}