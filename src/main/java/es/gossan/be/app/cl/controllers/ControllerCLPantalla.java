package es.gossan.be.app.cl.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.callcenter.PantallaCLDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cl.business.IPantallaCLBusiness;
import es.gossan.kernel.app.cl.mapper.PantallaCLMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CL.CONTROLLER_CL_PANTALLA)
public class ControllerCLPantalla extends BasicController<PantallaCLDTO, PantallaCLMapper, IPantallaCLBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCLPantalla.class);

    @Override
    @Autowired
    public void setBusiness(IPantallaCLBusiness pantallaCLBusiness) {
        super.setBusiness(pantallaCLBusiness);
    }

    @Override
    protected PantallaCLDTO getObjectFor(Long id) {
        return new PantallaCLDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
