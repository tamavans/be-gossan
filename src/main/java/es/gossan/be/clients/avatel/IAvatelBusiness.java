package es.gossan.be.clients.avatel;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IAvatelBusiness {

    void controlImpagosEfectivo(int diasAntiguedad, String fechaLimite) throws RuleException, BusinessException, ApiException;

}
