package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.almacen.IVCTOModeloCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVCTOModeloCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVCTOModeloCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVCTOMODELO)
public class ControllerCCIVCTOModelo extends BasicController<IVCTOModeloCCDTO, IVCTOModeloCCMapper, IIVCTOModeloCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVCTOModelo.class);

    @Override
    @Autowired
    protected void setBusiness(IIVCTOModeloCCBusiness ivCTOModeloCCBusiness) {
        super.setBusiness(ivCTOModeloCCBusiness);
    }

    @Override
    protected IVCTOModeloCCDTO getObjectFor(Long id) {
        return new IVCTOModeloCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
