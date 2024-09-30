package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.abonados.business.IPenalizacionCCBusiness;
import es.gossan.kernel.app.cc.abonados.mapper.PenalizacionCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_PENALIZACION)
public class ControllerCCPenalizacion extends BasicController<PenalizacionCCDTO, PenalizacionCCMapper, IPenalizacionCCBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCPenalizacion.class);

    @Autowired
    @Override
    protected void setBusiness(IPenalizacionCCBusiness penalizacionCCBusiness) {
        super.setBusiness(penalizacionCCBusiness);
    }

    @Override
    protected PenalizacionCCDTO getObjectFor(Long id) {
        return new PenalizacionCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
