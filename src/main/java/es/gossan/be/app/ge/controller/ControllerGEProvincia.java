package es.gossan.be.app.ge.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.direccion.ProvinciaGEDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ge.direccion.business.IProvinciaGEBusiness;
import es.gossan.kernel.app.ge.direccion.mapper.ProvinciaGEMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_PR_OVINCIA)
public class ControllerGEProvincia extends BasicController<ProvinciaGEDTO, ProvinciaGEMapper, IProvinciaGEBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEProvincia.class);

    @Override
    @Autowired
    public void setBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        super.setBusiness(provinciaGEBusiness);
    }

    @Override
    protected ProvinciaGEDTO getObjectFor(Long id) {
        return new ProvinciaGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
