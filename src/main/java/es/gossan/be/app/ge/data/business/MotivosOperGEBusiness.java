package es.gossan.be.app.ge.data.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.data.mapper.MotivosOperGEMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;

@Component("motivosOperGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MotivosOperGEBusiness extends AdapterBasicBusiness<MotivosOperGEDTO, MotivosOperGEMapper> implements IMotivosOperGEBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 4779799704187143214L;

    @Override
    @Autowired(required = true)
    public void setDao(MotivosOperGEMapper motivosOperGEDAO) {
        super.setDao(motivosOperGEDAO);
    }

    @Override
    public void init() {
    }
}