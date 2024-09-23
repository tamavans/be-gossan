package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cobros.MotivosDevCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.IMotivosDevCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.MotivosDevCOMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_MOTIVOSDEV)
public class ControllerCOMotivosDev extends BasicController<MotivosDevCODTO, MotivosDevCOMapper, IMotivosDevCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOMotivosDev.class);

    @Override
    @Autowired
    public void setBusiness(IMotivosDevCOBusiness motivosDevCOBusiness) {
        super.setBusiness(motivosDevCOBusiness);
    }

    @Override
    protected MotivosDevCODTO getObjectFor(Long id) {
        return new MotivosDevCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
