package es.gossan.be.app.cc.clientes.business;

import java.util.List;

import es.gossan.be.app.cc.clientes.mapper.ClienteFacturasCCMapper;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IClienteFacturasCCBusiness extends IBasicBusiness<ClienteFacturasCCDTO, ClienteFacturasCCMapper> {
    List<String> validarDelete(ClienteFacturasCCDTO dto) throws BusinessException;
}
