package es.gossan.be.app.ra.tarificacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.TipPlanTarifRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.tarificacion.TipPlanTarifRADTO;

@Component("tipPlanTarifRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipPlanTarifRABusiness extends AdapterBasicBusiness<TipPlanTarifRADTO, TipPlanTarifRAMapper> implements ITipPlanTarifRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -52958819719335237L;

    @Override
    @Autowired(required = true)
    public void setDao(TipPlanTarifRAMapper tipPlanTarifRADAO) {
        super.setDao(tipPlanTarifRADAO);
    }

    @Override
    public void init() {
    }
}