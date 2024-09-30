package es.gossan.be.app.pr.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.pr.FelixPRDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.pr.business.IFelixPRBusiness;
import es.gossan.kernel.app.pr.mapper.FelixPRMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PR.CONTROLLER_PR_FELIX)
public class ControllerPRFelix extends BasicController<FelixPRDTO, FelixPRMapper, IFelixPRBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerPRFelix.class);

    @Override
    @Autowired
    public void setBusiness(IFelixPRBusiness felixPRBusiness) {
        super.setBusiness(felixPRBusiness);
    }

    @Override
    protected FelixPRDTO getObjectFor(Long id) {
        return new FelixPRDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
