package es.gossan.be.app.mk.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.mk.comercial.ComercialMKDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.mk.business.IComercialMKBusiness;
import es.gossan.kernel.app.mk.mapper.ComercialMKMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.MK.CONTROLLER_MK_COMERCIAL)
public class ControllerMKComercial extends BasicController<ComercialMKDTO, ComercialMKMapper, IComercialMKBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerMKComercial.class);

    @Autowired
    @Override
    protected void setBusiness(IComercialMKBusiness comercialMKBusiness) {
        super.setBusiness(comercialMKBusiness);
    }

    @Override
    protected ComercialMKDTO getObjectFor(Long id) {
        return new ComercialMKDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
