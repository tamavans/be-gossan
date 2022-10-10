package es.gossan.be.push.controller.clients;

import java.util.Date;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.parlem.business.ParlemBbsNotificationsPRBusiness;
import es.gossan.be.clients.parlem.dto.ParlemBbsNotificaionPRStatusEnum;
import es.gossan.be.clients.parlem.dto.ParlemBbsNotificationPRDTO;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.PUSHCLI.PARLEM)
public class ControllerPushParlem {

    private static final Logger logger = Logger.getLogger(ControllerPushParlem.class);

    @Autowired
    ParlemBbsNotificationsPRBusiness parlemBbsNotificationsPRBusiness;

    @PostMapping(value = "/bbs-notifications", consumes = MediaType.TEXT_PLAIN_VALUE)
    public void bbsNotifications(@RequestBody String text) {
        try {
            logger.info(text);

            ParlemBbsNotificationPRDTO parlemBbsNotification = new ParlemBbsNotificationPRDTO();

            parlemBbsNotification.setDateIn(new Date());
            parlemBbsNotification.setNotification(text);
            parlemBbsNotification.setStatus(ParlemBbsNotificaionPRStatusEnum.NO_READ);

            parlemBbsNotificationsPRBusiness.create(parlemBbsNotification);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }
}
