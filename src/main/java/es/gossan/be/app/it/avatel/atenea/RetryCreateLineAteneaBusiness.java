package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface RetryCreateLineAteneaBusiness extends Serializable {

    String send(Long codCliente, Long codAbonado) throws RuleException, BusinessException, ApiException;
}
