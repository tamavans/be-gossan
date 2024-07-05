package es.gossan.be.app.pr.business;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.CalixPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.pr.CalixPRDTO;

@Component("calixPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CalixPRBusiness extends AdapterBasicBusiness<CalixPRDTO, CalixPRMapper> implements ICalixPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 912915601200224567L;

    @Override
    @Autowired(required = true)
    public void setDao(CalixPRMapper calixPRDAO) {
        super.setDao(calixPRDAO);
    }

    @Override
    public void init() {
    }

    @Override
    public List<CalixPRDTO> findByLocalidad(final long localidad) throws BusinessException {
        List<CalixPRDTO> list = null;
        try {
            list = getDao().findByLocalidad(new CalixPRDTO() {
                private static final long serialVersionUID = -7087258011651525514L;

                @SuppressWarnings("unused")
                public Long getLocalidad() {
                    return new Long(localidad);
                }
            });
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
        return list;
    }

}