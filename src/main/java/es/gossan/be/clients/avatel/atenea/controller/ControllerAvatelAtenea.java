package es.gossan.be.clients.avatel.atenea.controller;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.avatel.atenea.business.AvatelAteneaBusiness;
import es.gossan.be.clients.avatel.atenea.dto.PhoneTransactionInfo;
import es.gossan.be.config.ContextApp;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.GOSCLI.CONTROLLER_AVATEL_ATENEA)
public class ControllerAvatelAtenea {

    private static final Logger logger = Logger.getLogger(ControllerAvatelAtenea.class);

    @Autowired
    private ContextApp contextApp;
    @Autowired
    private AvatelAteneaBusiness avatelAteneaBusiness;

    @PostMapping(path = "/subscriber-confirm")
    public void subscriberConfirm(@RequestBody PhoneTransactionInfo phoneTransaction) {
        if (phoneTransaction.getCustomerId() == null || StringUtils.isBlank(phoneTransaction.getMsisdn())
                || StringUtils.isBlank(phoneTransaction.getTransactionId()) || phoneTransaction.getOperationDate() == null)
            throw new UnprocessableEntity("Faltan datos");
        logger.info(phoneTransactionToString(phoneTransaction));
        try {
            avatelAteneaBusiness.subscriberConfirm(phoneTransaction);
        } catch (RuleException re) {
            GosUserDTO user = contextApp.getUser();
            if (user != null) {
                logger.warn(String.format("User: %s PF: %s", user.getUsername(), user.getConnectionProfile().name()));
            }
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping(path = "/subscriber-dismiss")
    public void subscriberDismiss(@RequestBody PhoneTransactionInfo phoneTransaction) {
        if (phoneTransaction.getCustomerId() == null || StringUtils.isBlank(phoneTransaction.getMsisdn())
                || phoneTransaction.getOperationDate() == null)
            throw new UnprocessableEntity("Faltan datos");

        logger.info(phoneTransactionToString(phoneTransaction));

        try {
            avatelAteneaBusiness.subscriberDismiss(phoneTransaction);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    private String phoneTransactionToString(PhoneTransactionInfo phoneTransaction) {
        return new StringBuilder().append(phoneTransaction.getTransactionId()).append(",")//
                .append(phoneTransaction.getCustomerId()).append(",")//
                .append(phoneTransaction.getMsisdn()).append(",")//
                .append(phoneTransaction.getOperationDate() != null ? phoneTransaction.getOperationDate().getTime() : -1).toString();
    }
}
