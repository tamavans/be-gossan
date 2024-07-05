package es.gossan.be.app.ge.data.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ge.OperacionesLogGEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio OperacionesLogGE. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface OperacionesLogGEMapper extends BaseMapperInterface<OperacionesLogGEDTO> {

    void createOp(OperacionesLogGEDTO dto) throws SQLException, GossanMapperException;

    int updateOneMore(OperacionesLogGEDTO dto) throws SQLException, GossanMapperException;
}