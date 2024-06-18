package es.gossan.be.clients.avatel;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IAvatelBusiness {

    void controlImpagosEfectivo(int diasAntiguedad, String fechaLimite) throws RuleException, BusinessException, ApiException;

}
