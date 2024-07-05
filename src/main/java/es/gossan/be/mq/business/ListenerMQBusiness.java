package es.gossan.be.mq.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.be.mq.mapper.ListenerMQMapper;
import es.gossan.common.dto.mq.ListenerMQDTO;

@Component("listenerMQBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ListenerMQBusiness extends AdapterBasicBusiness<ListenerMQDTO, ListenerMQMapper> implements IListenerMQBusiness {

    private static final long serialVersionUID = 4607204298055946150L;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(ListenerMQMapper listenerMQDAO) {
        super.setDao(listenerMQDAO);
    }
}
