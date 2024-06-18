package es.gossan.be.app.it.masmovil.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IMasMovilBusiness {

    void recuperarAltaNuevas() throws BusinessException, RuleException, ApiException;

    void procesarPortabilidades() throws BusinessException, RuleException, ApiException;
}
