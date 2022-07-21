package es.gossan.be.app.it.masmovil.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IMasMovilBusiness {

    void recuperarAltaNuevas() throws BusinessException, RuleException, ApiException;

    void procesarPortabilidades() throws BusinessException, RuleException, ApiException;
}
