package es.gossan.be.app.co.cobros.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.CtasPagosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.co.cobros.CtasPagosCODTO;

@Component("ctasPagosCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CtasPagosCOBusiness extends AdapterBasicBusiness<CtasPagosCODTO, CtasPagosCOMapper> implements ICtasPagosCOBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6512983150363965172L;

    @Override
    @Autowired(required = true)
    public void setDao(CtasPagosCOMapper ctasPagosCODAO) {
        super.setDao(ctasPagosCODAO);
    }

    @Override
    public void init() {
    }
}