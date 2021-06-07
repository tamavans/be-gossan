package es.gossan.be.system.communication.mail.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;

public interface IConfigMailBusiness {
    ConfigMailDTO ofGsParam() throws BusinessException;

    ConfigMailDTO ofCliente(ClienteCCDTO cliente) throws BusinessException;
}
