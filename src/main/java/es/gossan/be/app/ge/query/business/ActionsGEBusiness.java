package es.gossan.be.app.ge.query.business;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.query.mapper.ActionsGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.query.ActionGEDTO;

@Component("actionsGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ActionsGEBusiness extends AdapterBasicBusiness<ActionGEDTO, ActionsGEMapper> implements IActionsGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -1622226987395754582L;

    @Override
    public void init() {
    }
}