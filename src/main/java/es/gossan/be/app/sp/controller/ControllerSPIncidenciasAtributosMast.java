package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAtributosMastSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasAtributosMastSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasAtributosMastSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIASATRIBUTOSMAST)
public class ControllerSPIncidenciasAtributosMast
        extends BasicController<IncidenciasAtributosMastSPDTO, IncidenciasAtributosMastSPMapper, IIncidenciasAtributosMastSPBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerSPIncidenciasAtributosMast.class);

    @Override
    protected IncidenciasAtributosMastSPDTO getObjectFor(Long id) {
        return new IncidenciasAtributosMastSPDTO(id);
    }

    @Override
    @Autowired
    public void setBusiness(IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness) {
        super.setBusiness(incidenciasAtributosMastSPBusiness);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
