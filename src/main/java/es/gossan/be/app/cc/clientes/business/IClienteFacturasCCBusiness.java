package es.gossan.be.app.cc.clientes.business;

import java.util.List;

import es.gossan.be.app.cc.clientes.mapper.ClienteFacturasCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IClienteFacturasCCBusiness extends IBasicBusiness<ClienteFacturasCCDTO, ClienteFacturasCCMapper> {
    List<String> validarDelete(ClienteFacturasCCDTO dto) throws BusinessException;
}