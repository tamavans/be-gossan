package es.gossan.be.app.ge.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.query.business.IQueryActionsGEBusiness;
import es.gossan.be.app.ge.query.mapper.QueryActionsGEMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.ge.query.QueryActionsGEDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_QUERY_ACTIONS)
public class ControllerGEQueryActions extends BasicController<QueryActionsGEDTO, QueryActionsGEMapper, IQueryActionsGEBusiness> {

    private static Logger logger = Logger.getLogger(ControllerGEQueryActions.class);

    @Override
    @Autowired
    public void setBusiness(IQueryActionsGEBusiness queryActionsGEBusiness) {
        super.setBusiness(queryActionsGEBusiness);
    }

    @Override
    protected QueryActionsGEDTO getObjectFor(Long id) {
        return new QueryActionsGEDTO();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
