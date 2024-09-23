package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.ProductoGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.data.business.IProductoGEBusiness;
import es.gossan.kernel.app.ge.data.mapper.ProductoGEMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_PR_ODUCTO)
public class ControllerGEProducto extends BasicController<ProductoGEDTO, ProductoGEMapper, IProductoGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEProducto.class);

    @Autowired
    @Override
    protected void setBusiness(IProductoGEBusiness productoGEBusiness) {
        super.setBusiness(productoGEBusiness);
    }

    @Override
    protected ProductoGEDTO getObjectFor(Long id) {
        return new ProductoGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
