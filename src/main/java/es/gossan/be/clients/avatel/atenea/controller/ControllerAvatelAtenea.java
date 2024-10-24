package es.gossan.be.clients.avatel.atenea.controller;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.clients.avatel.atenea.business.AvatelAteneaBusiness;
import es.gossan.be.clients.avatel.atenea.dto.PhoneTransactionInfo;
import es.gossan.be.core.BasicController;
import es.gossan.common.utils.BEURI;
import es.gossan.common.utils.IUtilsMessages;
import es.gossan.kernel.core.exceptions.ApiException;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.GOSCLI.CONTROLLER_AVATEL_ATENEA)
public class ControllerAvatelAtenea {

    private static final Logger logger = LoggerFactory.getLogger(ControllerAvatelAtenea.class);

    @Autowired
    private AvatelAteneaBusiness avatelAteneaBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping(path = "/subscriber-confirm")
    public void subscriberConfirm(@RequestBody PhoneTransactionInfo phoneTransaction) {
        try {
            if (phoneTransaction.getCustomerId() == null || StringUtils.isBlank(phoneTransaction.getMsisdn())
                    || StringUtils.isBlank(phoneTransaction.getTransactionId()) || phoneTransaction.getOperationDate() == null)
                throw new ApiException("Faltan datos");

            if (logger.isInfoEnabled())
                logger.info(phoneTransactionToString(phoneTransaction));

            avatelAteneaBusiness.subscriberConfirm(phoneTransaction);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/subscriber-dismiss")
    public void subscriberDismiss(@RequestBody PhoneTransactionInfo phoneTransaction) {
        try {
            if (phoneTransaction.getCustomerId() == null || StringUtils.isBlank(phoneTransaction.getMsisdn())
                    || phoneTransaction.getOperationDate() == null)
                throw new ApiException("Faltan datos");

            if (logger.isInfoEnabled())
                logger.info(phoneTransactionToString(phoneTransaction));

            avatelAteneaBusiness.subscriberDismiss(phoneTransaction);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    private String phoneTransactionToString(PhoneTransactionInfo phoneTransaction) {
        return new StringBuilder().append(phoneTransaction.getTransactionId()).append(",")//
                .append(phoneTransaction.getCustomerId()).append(",")//
                .append(phoneTransaction.getMsisdn()).append(",")//
                .append(phoneTransaction.getOperationDate() != null ? phoneTransaction.getOperationDate().getTime() : -1).toString();
    }
}
