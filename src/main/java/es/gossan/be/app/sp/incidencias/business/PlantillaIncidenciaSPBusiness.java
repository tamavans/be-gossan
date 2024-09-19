package es.gossan.be.app.sp.incidencias.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.PlantillaIncidenciaSPMapper;
import es.gossan.kernel.app.sp.incidencias.business.IPlanIncAsignacionesSPBusiness;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.PlanIncAsignacionesSPDTO;
import es.gossan.common.dto.app.sp.incidencias.PlantillaIncidenciaSPDTO;

@Component("plantillaIncidenciaSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlantillaIncidenciaSPBusiness extends AdapterBasicBusiness<PlantillaIncidenciaSPDTO, PlantillaIncidenciaSPMapper>
        implements IPlantillaIncidenciaSPBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 1101809793911035290L;

    @Autowired
    private IPlanIncAsignacionesSPBusiness planIncAsignacionesSPBusiness;

    @Override
    @Autowired(required = true)
    public void setDao(PlantillaIncidenciaSPMapper plantillaIncidenciaSPDAO) {
        super.setDao(plantillaIncidenciaSPDAO);
    }

    @Override
    public void init() {
    }

    private void deletePlanIncAsignacion(Long codPlantillaIncidencia) throws RuleException, BusinessException, ApiException {
        List<PlanIncAsignacionesSPDTO> plantillasIncidenciasAsignaciones;

        plantillasIncidenciasAsignaciones = planIncAsignacionesSPBusiness
                .find((new PlanIncAsignacionesSPDTO().setCodPlantillaIncidenciaObject(codPlantillaIncidencia)));

        for (PlanIncAsignacionesSPDTO plantillaIncidenciaAsignaciones : plantillasIncidenciasAsignaciones) {
            planIncAsignacionesSPBusiness.delete(plantillaIncidenciaAsignaciones);
        }
    }

    private void createPlanIncAsignacion(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException, ApiException {
        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (PlanIncAsignacionesSPDTO asignacion : dto.getAsignaciones()) {

                asignacion.setCodPlantillaIncidencia(dto.getId());

                planIncAsignacionesSPBusiness.create(asignacion);
            }
        }
    }

    @Override
    protected void beforeDelete(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        deletePlanIncAsignacion(dto.getId());
    }

    @Override
    protected void afterCreate(PlantillaIncidenciaSPDTO dto, PlantillaIncidenciaSPDTO created) throws RuleException, BusinessException, ApiException {
        super.afterCreate(dto, created);

        createPlanIncAsignacion(dto);
    }

    @Override
    protected void afterModify(PlantillaIncidenciaSPDTO dto) throws RuleException, BusinessException, ApiException {
        super.afterModify(dto);

        deletePlanIncAsignacion(dto.getId());

        createPlanIncAsignacion(dto);
    }

}