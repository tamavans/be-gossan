package es.gossan.be.app.ge.query.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ge.query.QueryGEDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio QueryGE. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface QueryGEMapper extends BaseMapperInterface<QueryGEDTO> {

    Long obtenerOrdenMaximo(QueryGEDTO dto) throws SQLException, GossanMapperException;

    List<String> permisosQuerys() throws SQLException, GossanMapperException;
}