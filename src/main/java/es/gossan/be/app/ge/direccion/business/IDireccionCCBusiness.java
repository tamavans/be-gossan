package es.gossan.be.app.ge.direccion.business;

import es.gossan.be.app.ge.direccion.mapper.DireccionCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IDireccionCCBusiness extends IBasicBusiness<DireccionCCDTO, DireccionCCMapper> {

    DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException;
}