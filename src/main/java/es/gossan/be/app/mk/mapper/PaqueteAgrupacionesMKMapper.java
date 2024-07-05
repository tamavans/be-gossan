package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PaqueteAgrupacionesMK. *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaqueteAgrupacionesMKMapper extends BaseMapperInterface<PaqueteAgrupacionesMKDTO> {
    void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws SQLException, GossanMapperException;
}