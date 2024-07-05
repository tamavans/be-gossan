package es.gossan.be.app.pr.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.IPTVPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.pr.IPTVPRDTO;

@Component("iptvPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IPTVPRBusiness extends AdapterBasicBusiness<IPTVPRDTO, IPTVPRMapper> implements IIPTVPRBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 8735552759978770657L;

    @Override
    @Autowired(required = true)
    public void setDao(IPTVPRMapper iptvPRDAO) {
        super.setDao(iptvPRDAO);
    }

    @Override
    public void init() {
    }
}