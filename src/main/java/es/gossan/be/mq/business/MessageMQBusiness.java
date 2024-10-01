package es.gossan.be.mq.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.mq.business.IListenerMQBusiness;
import es.gossan.kernel.mq.business.IQueueMQBusiness;
import es.gossan.be.mq.connector.GossanMQConnector;
import es.gossan.be.mq.mapper.MessageMQMapper;
import es.gossan.common.dto.mq.ListenerMQDTO;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;

@Component("messageMQBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class MessageMQBusiness extends AdapterBasicBusiness<MessageMQDTO, MessageMQMapper> implements IMessageMQBusiness {

    private static final long serialVersionUID = -864217273572582699L;

    @Autowired(required = false)
    private GossanMQConnector gossanMQConnector;
    @Autowired
    private IListenerMQBusiness listenerMQBusiness;
    @Autowired
    private IQueueMQBusiness queueMQBusiness;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    @Autowired(required = true)
    public void setDao(MessageMQMapper messageMQDAO) {
        super.setDao(messageMQDAO);
    }

    @Override
    protected void beforeCreate(MessageMQDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);

        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El mensaje es obligatorio");

        if (StringUtils.isBlank(dto.getMessage())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "El mensaje del mensaje es obligatorio");
        }

        if (dto.getDateEx() != null && dto.getDateEx().before(new Date())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "La fecha de ejecución debe ser superior a la fecha actual");
        }

        if (dto.getQueue() == null || dto.getQueue().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "No se indica la cola del mensaje");
        }
    }

    @Override
    public MessageMQDTO create(MessageMQDTO dto) throws BusinessException, RuleException, ApiException {

        if (isMQActive()) {
            List<QueueMQDTO> listQueue = queueMQBusiness.find(dto.getQueue());

            if (listQueue != null && !listQueue.isEmpty()) {

                List<ListenerMQDTO> listListener = listenerMQBusiness.find(new ListenerMQDTO(dto.getQueue()));

                if (listListener != null && !listListener.isEmpty()) {

                    return super.create(dto);
                }
            }
        }

        return null;
    }

    private boolean isMQActive() {
        return (gossanMQConnector != null && !StringUtils.isBlank(gossanMQConnector.urlContextService()));
    }

}
