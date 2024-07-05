package es.gossan.be.app.sp.incidencias.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.PlanIncAsignacionesSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.sp.incidencias.PlanIncAsignacionesSPDTO;

@Component("planIncAsignacionesSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PlanIncAsignacionesSPBusiness extends AdapterBasicBusiness<PlanIncAsignacionesSPDTO, PlanIncAsignacionesSPMapper>
        implements IPlanIncAsignacionesSPBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 4517158864012229534L;

    @Override
    @Autowired(required = true)
    public void setDao(PlanIncAsignacionesSPMapper planIncAsignacionesSPDAO) {
        super.setDao(planIncAsignacionesSPDAO);
    }

    @Override
    public void init() {
    }
}