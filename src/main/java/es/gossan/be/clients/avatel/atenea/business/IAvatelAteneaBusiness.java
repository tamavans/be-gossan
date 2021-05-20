package es.gossan.be.clients.avatel.atenea.business;

import java.io.Serializable;

import es.gossan.be.clients.avatel.atenea.dto.PhoneTransactionInfo;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IAvatelAteneaBusiness extends Serializable {

    void subscriberConfirm(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException;

    void subscriberDismiss(PhoneTransactionInfo phoneTransaction) throws RuleException, BusinessException;
}
