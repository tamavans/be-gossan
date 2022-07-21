package es.gossan.be.clients.avatel.atenea.business;

import java.io.Serializable;

import es.gossan.be.clients.avatel.atenea.dto.PhoneTransactionInfo;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface AvatelAteneaBusiness extends Serializable {

    void subscriberConfirm(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException, ApiException;

    void subscriberDismiss(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException, ApiException;
}
