package es.gossan.be.app.ra.tarificacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.FranConsumoRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.tarificacion.FranConsumoRADTO;

@Component("franConsumoRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FranConsumoRABusiness extends AdapterBasicBusiness<FranConsumoRADTO, FranConsumoRAMapper> implements IFranConsumoRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -961684590500837363L;

    @Override
    @Autowired(required = true)
    public void setDao(FranConsumoRAMapper franConsumoRADAO) {
        super.setDao(franConsumoRADAO);
    }

    @Override
    public void init() {
    }
}