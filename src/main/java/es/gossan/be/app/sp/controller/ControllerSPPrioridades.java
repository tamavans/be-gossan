package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.data.business.IPrioridadesSPBusiness;
import es.gossan.kernel.app.sp.data.mapper.PrioridadesSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_PRIORIDADES)
public class ControllerSPPrioridades extends BasicController<PrioridadesSPDTO, PrioridadesSPMapper, IPrioridadesSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPPrioridades.class);

    @Override
    @Autowired
    public void setBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        super.setBusiness(prioridadesSPBusiness);
    }

    @Override
    protected PrioridadesSPDTO getObjectFor(Long id) {
        return new PrioridadesSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
