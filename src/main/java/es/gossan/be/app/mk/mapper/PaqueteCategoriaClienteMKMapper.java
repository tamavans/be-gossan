package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.PaqueteCategoriaClienteMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RangoComisionesMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaqueteCategoriaClienteMKMapper extends BaseMapperInterface<PaqueteCategoriaClienteMKDTO> {

    public Long exists(PaqueteCategoriaClienteMKDTO dto) throws SQLException, GossanMapperException;

}