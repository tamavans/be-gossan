package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AgrupacionesDescuentosMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AgrupacionesDescuentosMKMapper extends BaseMapperInterface<AgrupacionesDescuentosMKDTO> {

    void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws SQLException, GossanMapperException;
}