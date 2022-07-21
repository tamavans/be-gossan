package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface ContractAdditionalBonusBusiness extends Serializable {

    void crontract(Long customerId, Long subscriberId, Long[] selectedBonus) throws RuleException, BusinessException, ApiException;
}
