package es.gossan.be.push.controller.clients;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.mq.business.IMessageMQBusiness;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.StatusMessageMQ;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PUSHCLI.PARLEM)
public class ControllerPushParlem {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPushParlem.class);

    @Autowired
    IMessageMQBusiness messageMQBusiness;

    @PostMapping(value = "/bbs-notifications", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public void bbsNotifications(@RequestBody MultiValueMap<String, String> requestBody) {
        try {
            if (logger.isInfoEnabled())
                logger.info(requestBody.toString());

            MessageMQDTO message = new MessageMQDTO();

            message.setDateIn(new Date());
            message.setQueue(new QueueMQDTO(ConstantesMQ.Queues.Parlem.BBS_NOTIFICATION));
            message.setMessage(requestBody.getFirst("BSS"));
            message.setStatus(StatusMessageMQ.NO_READ);

            messageMQBusiness.create(message);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
