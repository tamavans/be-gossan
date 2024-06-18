package es.gossan.be.clients.emagina.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IEmaginaMigracionGDBusiness {

    void controlMigracionGestionDocumental(Long codCliente) throws RuleException, BusinessException, ApiException;

}
