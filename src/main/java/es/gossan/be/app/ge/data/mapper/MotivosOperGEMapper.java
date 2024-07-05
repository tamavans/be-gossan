package es.gossan.be.app.ge.data.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ge.MotivosOperGEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio MotivosOperGE. * *
 * 
 * @author jmsanchezmartagon
 */
public interface MotivosOperGEMapper extends BaseMapperInterface<MotivosOperGEDTO> {

    Long exists(MotivosOperGEDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(MotivosOperGEDTO dto) throws GossanMapperException, SQLException;
}