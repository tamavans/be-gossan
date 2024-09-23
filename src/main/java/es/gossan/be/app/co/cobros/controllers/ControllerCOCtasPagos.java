package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cobros.CtasPagosCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.ICtasPagosCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.CtasPagosCOMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CTASPAGOS)
public class ControllerCOCtasPagos extends BasicController<CtasPagosCODTO, CtasPagosCOMapper, ICtasPagosCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCtasPagos.class);

    @Override
    protected CtasPagosCODTO getObjectFor(Long id) {
        return new CtasPagosCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    @Autowired
    public void setBusiness(ICtasPagosCOBusiness ctasPagosCOBusiness) {
        super.setBusiness(ctasPagosCOBusiness);
    }
}
