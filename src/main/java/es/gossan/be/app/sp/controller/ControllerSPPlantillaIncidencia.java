package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.PlantillaIncidenciaSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IPlantillaIncidenciaSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.PlantillaIncidenciaSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_PLANTILLAINCIDENCIA)
public class ControllerSPPlantillaIncidencia
        extends BasicController<PlantillaIncidenciaSPDTO, PlantillaIncidenciaSPMapper, IPlantillaIncidenciaSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPPlantillaIncidencia.class);

    @Override
    @Autowired
    public void setBusiness(IPlantillaIncidenciaSPBusiness plantillaIncidenciaSPBusiness) {
        super.setBusiness(plantillaIncidenciaSPBusiness);
    }

    @Override
    protected PlantillaIncidenciaSPDTO getObjectFor(Long id) {
        PlantillaIncidenciaSPDTO p = new PlantillaIncidenciaSPDTO();
        p.setId(id);
        return p;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
