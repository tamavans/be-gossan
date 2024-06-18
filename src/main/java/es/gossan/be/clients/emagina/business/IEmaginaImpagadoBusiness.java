package es.gossan.be.clients.emagina.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IEmaginaImpagadoBusiness {

    void gestionarImpagados() throws RuleException, BusinessException, ApiException;

    void gestionarImpagadosNoSage() throws RuleException, BusinessException;
}
