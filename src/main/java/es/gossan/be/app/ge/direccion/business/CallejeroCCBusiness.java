package es.gossan.be.app.ge.direccion.business;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.CallejeroCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.ge.direccion.CallejeroCCDTO;

@Component("callejeroCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CallejeroCCBusiness extends AdapterBasicBusiness<CallejeroCCDTO, CallejeroCCMapper> implements ICallejeroCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 4780102564618677866L;

    @Override
    @Autowired(required = true)
    public void setDao(CallejeroCCMapper callejeroCCDAO) {
        super.setDao(callejeroCCDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeFindById(CallejeroCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getCodCallejero())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    protected void afterFindById(CallejeroCCDTO dto) throws RuleException, BusinessException {
        // super.afterFindById(dto);
    }
}