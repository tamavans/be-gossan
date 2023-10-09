package es.gossan.be.app.co.cobros.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.CobroCODTO;

public interface CobrosCOBusiness {
    void chargesCreditCard(CobroCODTO cobro) throws BusinessException, RuleException, ApiException;
}
