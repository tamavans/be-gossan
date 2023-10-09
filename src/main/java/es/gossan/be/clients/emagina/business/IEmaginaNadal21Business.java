package es.gossan.be.clients.emagina.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IEmaginaNadal21Business {

    void contratarEmaginaTvNadal21(Long codCliente) throws RuleException, BusinessException, ApiException;

    String controlEmaginaTvNadal21(Integer meses, Integer dias) throws BusinessException, RuleException, ApiException;

}
