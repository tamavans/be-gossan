package es.gossan.be.clients.emagina.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IEmaginaImpagadoBusiness {

    void gestionarImpagados() throws RuleException, BusinessException, ApiException;

    void gestionarImpagadosNoSage() throws RuleException, BusinessException;
}
