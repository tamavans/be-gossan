package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.ServicioProvisionMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ServiciosMK. * *
 * 
 * @author jmsanchezmartagon
 */
public interface ServicioProvisionMKMapper extends BaseMapperInterface<ServicioProvisionMKDTO> {

    List<ServicioProvisionMKDTO> findByPaquetes(ServicioProvisionMKDTO dto) throws SQLException, GossanMapperException;
}