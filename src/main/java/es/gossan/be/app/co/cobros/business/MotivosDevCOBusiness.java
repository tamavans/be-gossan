package es.gossan.be.app.co.cobros.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.MotivosDevCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.co.cobros.MotivosDevCODTO;

@Component("motivosDevCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MotivosDevCOBusiness extends AdapterBasicBusiness<MotivosDevCODTO, MotivosDevCOMapper> implements IMotivosDevCOBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 8566339619377577573L;

    @Override
    @Autowired(required = true)
    public void setDao(MotivosDevCOMapper motivosDevCODAO) {
        super.setDao(motivosDevCODAO);
    }

    @Override
    public void init() {
    }

}