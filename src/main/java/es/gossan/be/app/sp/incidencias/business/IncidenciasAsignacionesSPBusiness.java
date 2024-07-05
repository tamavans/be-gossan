package es.gossan.be.app.sp.incidencias.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.IncidenciasAsignacionesSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;

@Component("incidenciasAsignacionesSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IncidenciasAsignacionesSPBusiness extends AdapterBasicBusiness<IncidenciasAsignacionesSPDTO, IncidenciasAsignacionesSPMapper>
        implements IIncidenciasAsignacionesSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -712847755936701496L;

    @Override
    @Autowired(required = true)
    public void setDao(IncidenciasAsignacionesSPMapper incidenciasAsignacionesSPDAO) {
        super.setDao(incidenciasAsignacionesSPDAO);
    }

    @Override
    public void init() {
    }

    @Override
    public void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidenciaPaso() == null || dto.getIncidenciaPaso().getIncidencia() == null
                || dto.getIncidenciaPaso().getIncidencia().getId() == null || dto.getIncidenciaPaso().getCodSeq() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetros");
        }
        try {
            getDao().actualizarIncidenciasAsignaciones(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public void deleteIncidencia(long id) throws BusinessException {
        try {
            getDao().deleteIncidencia(id);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}