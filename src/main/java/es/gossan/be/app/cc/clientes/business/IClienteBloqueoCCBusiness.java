package es.gossan.be.app.cc.clientes.business;

import es.gossan.be.app.cc.clientes.mapper.ClienteBloqueoCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.ClienteBloqueoCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IClienteBloqueoCCBusiness extends IBasicBusiness<ClienteBloqueoCCDTO, ClienteBloqueoCCMapper> {

    long bloqueado(ClienteBloqueoCCDTO dto) throws BusinessException;

    void bloquearPorIncidencia(ClienteBloqueoCCDTO dto) throws BusinessException;
}