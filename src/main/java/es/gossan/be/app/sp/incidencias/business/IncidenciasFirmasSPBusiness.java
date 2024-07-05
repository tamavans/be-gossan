package es.gossan.be.app.sp.incidencias.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.IncidenciasFirmasSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasFirmasSPDTO;

@Component("incidenciasFirmasSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasFirmasSPBusiness extends AdapterBasicBusiness<IncidenciasFirmasSPDTO, IncidenciasFirmasSPMapper>
        implements IIncidenciasFirmasSPBusiness {
    /**
     * serail uid
     */
    private static final long serialVersionUID = 4884465028816466684L;

    @Override
    @Autowired(required = true)
    public void setDao(IncidenciasFirmasSPMapper incidenciasFirmasSPDAO) {
        super.setDao(incidenciasFirmasSPDAO);
    }

    @Override
    public void init() {
    }
}