package es.gossan.be.app.cc.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVOrdenesCCBusiness;
import es.gossan.be.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-orden")
public class ControllerCCIVOrdenes extends BasicController<IVOrdenesCCDTO, IVOrdenesCCMapper, IIVOrdenesCCBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCCIVOrdenes.class);

    @Override
    @Autowired
    public void setBusiness(IIVOrdenesCCBusiness ivOrdenesCCBusiness) {
        super.setBusiness(ivOrdenesCCBusiness);
    }

    @Override
    protected IVOrdenesCCDTO getObjectFor(Long id) {

        return new IVOrdenesCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
