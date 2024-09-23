package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.data.business.IMotivosOperGEBusiness;
import es.gossan.kernel.app.ge.data.mapper.MotivosOperGEMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_MOTIVOSOPER)
public class ControllerGEMotivosOper extends BasicController<MotivosOperGEDTO, MotivosOperGEMapper, IMotivosOperGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEMotivosOper.class);

    @Override
    @Autowired
    public void setBusiness(IMotivosOperGEBusiness motivosOperGEBusiness) {
        super.setBusiness(motivosOperGEBusiness);
    }

    @Override
    protected MotivosOperGEDTO getObjectFor(Long id) {
        return new MotivosOperGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
