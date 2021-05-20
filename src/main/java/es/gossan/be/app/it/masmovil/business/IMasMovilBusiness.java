package es.gossan.be.app.it.masmovil.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IMasMovilBusiness {

    void recuperarAltaNuevas() throws BusinessException, RuleException;

    void procesarPortabilidades() throws BusinessException, RuleException;
}
