package es.gossan.be.app.sp.data.business;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.data.mapper.RelTipoResultadoSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.RelTipoResultadoSPDTO;

@Component("relTipoResultadoSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RelTipoResultadoSPBusiness extends AdapterBasicBusiness<RelTipoResultadoSPDTO, RelTipoResultadoSPMapper>
        implements IRelTipoResultadoSPBusiness {

    /**
     * uid
     */
    private static final long serialVersionUID = 8685947340268782395L;

    @Override
    public void init() {

    }

    @Override
    protected void securityModify(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void beforeFindById(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getResultado() == null || dto.getResultado().getId() == null || dto.getTipo() == null
                || dto.getTipo().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void beforeDelete(RelTipoResultadoSPDTO dto) throws RuleException, BusinessException, ApiException {
        // TODO Auto-generated method stub
        super.beforeDelete(dto);
    }

}
