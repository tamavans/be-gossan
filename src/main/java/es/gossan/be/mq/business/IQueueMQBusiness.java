package es.gossan.be.mq.business;

import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.be.mq.mapper.QueueMQMapper;
import es.gossan.common.dto.mq.QueueMQDTO;

public interface IQueueMQBusiness extends IBasicBusiness<QueueMQDTO, QueueMQMapper> {

}
