package es.gossan.be.app.ge.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.query.business.IActionsGEBusiness;
import es.gossan.be.app.ge.query.mapper.ActionsGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.query.ActionGEDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_ACTIONS)
public class ControllerGEActions extends BasicController<ActionGEDTO, ActionsGEMapper, IActionsGEBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGEActions.class);

    @Override
    @Autowired
    public void setBusiness(IActionsGEBusiness queryActionsGEBusiness) {
        super.setBusiness(queryActionsGEBusiness);
    }

    @Override
    protected ActionGEDTO getObjectFor(Long id) {
        return new ActionGEDTO();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
