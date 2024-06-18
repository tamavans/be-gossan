package es.gossan.be.clients.avatel.atenea.business;

import java.io.Serializable;

import es.gossan.be.clients.avatel.atenea.dto.PhoneTransactionInfo;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface AvatelAteneaBusiness extends Serializable {

    void subscriberConfirm(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException, ApiException;

    void subscriberDismiss(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException, ApiException;
}
