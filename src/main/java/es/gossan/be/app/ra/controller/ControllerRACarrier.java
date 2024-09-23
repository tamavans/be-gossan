package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.llamadas.CarrierRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.llamadas.business.ICarrierRABusiness;
import es.gossan.kernel.app.ra.llamadas.mapper.CarrierRAMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_CARRIER)
public class ControllerRACarrier extends BasicController<CarrierRADTO, CarrierRAMapper, ICarrierRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRACarrier.class);

    @Override
    @Autowired
    public void setBusiness(ICarrierRABusiness carrierRABusiness) {
        super.setBusiness(carrierRABusiness);
    }

    @Override
    protected CarrierRADTO getObjectFor(Long id) {
        return new CarrierRADTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
