package es.gossan.be.mq.business;

import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.be.mq.mapper.MessageMQMapper;
import es.gossan.common.dto.mq.MessageMQDTO;

public interface IMessageMQBusiness extends IBasicBusiness<MessageMQDTO, MessageMQMapper> {

}
