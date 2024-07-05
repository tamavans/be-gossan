package es.gossan.be.app.ra.llamadas.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.mapper.CarrierRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.llamadas.CarrierRADTO;

@Component("carrierRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CarrierRABusiness extends AdapterBasicBusiness<CarrierRADTO, CarrierRAMapper> implements ICarrierRABusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 1468654815227656612L;

    @Override
    @Autowired(required = true)
    public void setDao(CarrierRAMapper carrierRADAO) {
        super.setDao(carrierRADAO);
    }

    @Override
    public void init() {
    }
}