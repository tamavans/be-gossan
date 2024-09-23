package es.gossan.be.app.cc.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVProveedorCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVProveedorCCMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVPROVEEDOR)
public class ControllerCCIVProveedor extends BasicController<IVProveedorCCDTO, IVProveedorCCMapper, IIVProveedorCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVProveedor.class);

    @Override
    @Autowired
    public void setBusiness(IIVProveedorCCBusiness ivProveedorCCBusiness) {
        super.setBusiness(ivProveedorCCBusiness);
    }

    @Override
    protected IVProveedorCCDTO getObjectFor(Long id) {
        return new IVProveedorCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
