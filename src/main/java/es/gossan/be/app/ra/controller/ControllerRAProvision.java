package es.gossan.be.app.ra.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ra.alarmas.ProvisionRADTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.ra.alarmas.mapper.ProvisionRAMapper;
import es.gossan.kernel.app.ra.llamadas.business.IProvisionRABusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.RA.CONTROLLER_RA_PROVISION)
public class ControllerRAProvision extends BasicController<ProvisionRADTO, ProvisionRAMapper, IProvisionRABusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerRAProvision.class);

    @Autowired
    @Override
    protected void setBusiness(IProvisionRABusiness provisionRABusiness) {
        super.setBusiness(provisionRABusiness);
    }

    @Override
    protected ProvisionRADTO getObjectFor(Long id) {
        ProvisionRADTO p = new ProvisionRADTO();
        p.setId(id);
        return p;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
