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

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.mq.ConstantesMQ;
import es.gossan.common.dto.mq.MessageMQDTO;
import es.gossan.common.dto.mq.QueueMQDTO;
import es.gossan.common.dto.mq.StatusMessageMQ;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.mq.business.IMessageMQBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PUSHCLI.PARLEM)
public class ControllerPushParlem {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPushParlem.class);

    @Autowired
    private IMessageMQBusiness messageMQBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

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
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
