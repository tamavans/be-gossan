package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.RangoComisionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RangoComisionesMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface RangoComisionesMKMapper extends BaseMapperInterface<RangoComisionesMKDTO> {

    Integer exists(RangoComisionesMKDTO dto) throws SQLException, GossanMapperException;
}