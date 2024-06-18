package es.gossan.be.app.cc.clientes.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;

public interface ValidarClienteCCBusiness {

    void checkForNew(ClienteCCDTO dto) throws RuleException, BusinessException, ApiException;

    void checkForUpdate(ClienteCCDTO dto, ClienteCCDTO original) throws RuleException, BusinessException, ApiException;
}
