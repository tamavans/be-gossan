package es.gossan.be.app.ra.tarificacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.RedondeoRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ra.tarificacion.RedondeoRADTO;

@Component("redondeoRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class RedondeoRABusiness extends AdapterBasicBusiness<RedondeoRADTO, RedondeoRAMapper> implements IRedondeoRABusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -6135366692303718135L;

    @Override
    @Autowired(required = true)
    public void setDao(RedondeoRAMapper redondeoRADAO) {
        super.setDao(redondeoRADAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeModify(RedondeoRADTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao:  # El dto es nulo - " + getDao().getClass().getName());
        }
    }
}