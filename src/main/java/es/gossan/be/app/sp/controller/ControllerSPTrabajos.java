package es.gossan.be.app.sp.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.TrabajosSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.data.business.ITrabajosSPBusiness;
import es.gossan.kernel.app.sp.data.mapper.TrabajosSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_TRABAJOS)
public class ControllerSPTrabajos extends BasicController<TrabajosSPDTO, TrabajosSPMapper, ITrabajosSPBusiness> {

    private static Logger logger = Logger.getLogger(ControllerSPTrabajos.class);

    @Override
    @Autowired
    public void setBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        super.setBusiness(trabajosSPBusiness);
    }

    @Override
    protected TrabajosSPDTO getObjectFor(Long id) {
        return new TrabajosSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
