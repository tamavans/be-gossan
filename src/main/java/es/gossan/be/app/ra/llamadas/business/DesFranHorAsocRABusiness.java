package es.gossan.be.app.ra.llamadas.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.mapper.DesFranHorAsocRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.llamadas.DesFranHorAsocRADTO;

@Component("desFranHorAsocRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class DesFranHorAsocRABusiness extends AdapterBasicBusiness<DesFranHorAsocRADTO, DesFranHorAsocRAMapper> implements IDesFranHorAsocRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 2049608244346413717L;

    @Override
    @Autowired(required = true)
    public void setDao(DesFranHorAsocRAMapper desFranHorAsocRADAO) {
        super.setDao(desFranHorAsocRADAO);
    }

    @Override
    public void init() {
    }
}