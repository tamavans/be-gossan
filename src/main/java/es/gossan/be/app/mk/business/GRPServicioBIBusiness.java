package es.gossan.be.app.mk.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.GRPServicioBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.mk.comercial.GRPServicioBIDTO;

@Component("grpServicioBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class GRPServicioBIBusiness extends AdapterBasicBusiness<GRPServicioBIDTO, GRPServicioBIMapper> implements IGRPServicioBIBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 5709470054822302605L;

    @Override
    @Autowired(required = true)
    public void setDao(GRPServicioBIMapper grpServicioBIDAO) {
        super.setDao(grpServicioBIDAO);
    }

    @Override
    public void init() {
    }
}