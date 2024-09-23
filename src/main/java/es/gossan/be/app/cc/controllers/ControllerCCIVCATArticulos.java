package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.almacen.IVCATArticulosCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVCATArticulosCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVCATArticulosCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVCATARTICULOS)
public class ControllerCCIVCATArticulos extends BasicController<IVCATArticulosCCDTO, IVCATArticulosCCMapper, IIVCATArticulosCCBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCIVCATArticulos.class);

    @Autowired
    @Override
    protected void setBusiness(IIVCATArticulosCCBusiness ivCATArticulosCCBusiness) {
        super.setBusiness(ivCATArticulosCCBusiness);
    }

    @Override
    protected IVCATArticulosCCDTO getObjectFor(Long id) {
        return new IVCATArticulosCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
