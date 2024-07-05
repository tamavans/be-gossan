package es.gossan.be.app.sp.data.business;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.data.mapper.RelTipoTrabajoSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.RelTipoTrabajoSPDTO;

@Component("relTipoTrabajoSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RelTipoTrabajoSPBusiness extends AdapterBasicBusiness<RelTipoTrabajoSPDTO, RelTipoTrabajoSPMapper> implements IRelTipoTrabajoSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 915241445871313996L;

    @Override
    public void init() {
    }

    @Override
    protected void securityModify(RelTipoTrabajoSPDTO dto) throws RuleException, BusinessException {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void beforeFindById(RelTipoTrabajoSPDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getTrabajo() == null || dto.getTrabajo().getId() == null || dto.getTipo() == null || dto.getTipo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }
}
