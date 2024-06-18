package es.gossan.be.app.cc.clientes.business;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;

public interface ConfigureClienteCCBusiness {

    void setUpForNew(ClienteCCDTO dto) throws BusinessException;

    void setUpForUpdate(ClienteCCDTO dto, ClienteCCDTO original) throws BusinessException;
}
