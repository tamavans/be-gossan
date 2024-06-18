package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ChangeSimAteneaBusiness extends Serializable {

    void changeSIM(Long codAbonado, String newIccid, boolean charge) throws RuleException, BusinessException, ApiException;
}
