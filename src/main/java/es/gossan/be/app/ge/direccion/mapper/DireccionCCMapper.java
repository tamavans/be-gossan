package es.gossan.be.app.ge.direccion.mapper;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.ge.direccion.DireccionCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio DireccionCC. * *
 * 
 * @author jmsanchezmartagon
 */
public interface DireccionCCMapper extends BaseMapperInterface<DireccionCCDTO> {

    DireccionCCDTO obtenerDireccionCliente(ClienteCCDTO cliente) throws BusinessException;

}