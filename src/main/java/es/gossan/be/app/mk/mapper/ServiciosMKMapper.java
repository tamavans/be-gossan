package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ServiciosMK. * *
 * 
 * @author jmsanchezmartagon
 */
public interface ServiciosMKMapper extends BaseMapperInterface<ServiciosMKDTO> {

    List<String> obtenerPaquetes(ServiciosMKDTO dto) throws SQLException, GossanMapperException;

    List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws SQLException, GossanMapperException;

    List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws SQLException, GossanMapperException;
}