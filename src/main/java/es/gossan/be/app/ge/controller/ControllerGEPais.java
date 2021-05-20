package es.gossan.be.app.ge.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.direccion.business.IPaisGEBusiness;
import es.gossan.be.app.ge.direccion.mapper.PaisGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_PAIS)
public class ControllerGEPais extends BasicController<PaisGEDTO, PaisGEMapper, IPaisGEBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGEPais.class);

    @Override
    @Autowired
    public void setBusiness(IPaisGEBusiness paisGEBusiness) {
        super.setBusiness(paisGEBusiness);
    }

    @Override
    protected PaisGEDTO getObjectFor(Long id) {
        return new PaisGEDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
