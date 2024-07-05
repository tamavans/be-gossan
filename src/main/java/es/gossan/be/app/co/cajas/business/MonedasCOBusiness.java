package es.gossan.be.app.co.cajas.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cajas.mapper.MonedasCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.co.cajas.MonedasCODTO;

@Component("monedasCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MonedasCOBusiness extends AdapterBasicBusiness<MonedasCODTO, MonedasCOMapper> implements IMonedasCOBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -5954584268103219875L;

    @Override
    @Autowired(required = true)
    public void setDao(MonedasCOMapper monedasCODAO) {
        super.setDao(monedasCODAO);
    }

    @Override
    public void init() {
    }
}