package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesMKDTO;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AgrupacionesMK.
 * 
 * @author jmsanchezmartagon *
 */
public interface AgrupacionesMKMapper extends BaseMapperInterface<AgrupacionesMKDTO> {

    //

    List<AgrupacionesMKDTO> obtenerAgrupacionesPaquete(PaqueteAgrupacionesMKDTO dto) throws SQLException, GossanMapperException;

    List<AgrupacionesMKDTO> obtenerOfertas(AgrupacionesMKDTO dto) throws SQLException, GossanMapperException;
}