package es.gossan.be.clients.emagina.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IEmaginaMigracionGDBusiness {

    void controlMigracionGestionDocumental(Long codCliente) throws RuleException, BusinessException, ApiException;

}
