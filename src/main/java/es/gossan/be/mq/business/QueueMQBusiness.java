package es.gossan.be.mq.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.be.mq.mapper.QueueMQMapper;
import es.gossan.common.dto.mq.QueueMQDTO;

@Component("queueMQBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class QueueMQBusiness extends AdapterBasicBusiness<QueueMQDTO, QueueMQMapper> implements IQueueMQBusiness {

    private static final long serialVersionUID = -3738623331861750283L;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(QueueMQMapper queueMQDAO) {
        super.setDao(queueMQDAO);
    }
}
