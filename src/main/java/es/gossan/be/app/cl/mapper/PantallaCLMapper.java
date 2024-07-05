package es.gossan.be.app.cl.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.callcenter.PantallaCLDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PantallaCL. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PantallaCLMapper extends BaseMapperInterface<PantallaCLDTO> {

    void updateToDelPantallas(PantallaCLDTO dto) throws SQLException, GossanMapperException;

    void updateToDelAcciones(PantallaCLDTO dto) throws SQLException, GossanMapperException;

    void updateToDelAsistente(PantallaCLDTO dto) throws SQLException, GossanMapperException;
}