package es.gossan.be.app.sp.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.sp.incidencias.PlantillaSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IPlantillaSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.PlantillaSPMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_PLANTILLA)
public class ControllerSPPlantilla extends BasicController<PlantillaSPDTO, PlantillaSPMapper, IPlantillaSPBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerSPPlantilla.class);

    @Override
    @Autowired
    public void setBusiness(IPlantillaSPBusiness plantillaSPBusiness) {
        super.setBusiness(plantillaSPBusiness);
    }

    @Override
    protected PlantillaSPDTO getObjectFor(Long id) {
        return new PlantillaSPDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
