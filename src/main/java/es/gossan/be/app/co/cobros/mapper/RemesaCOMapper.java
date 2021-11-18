package es.gossan.be.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.be.core.BaseMapperInterface;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.RemesaCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RemesaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface RemesaCOMapper extends BaseMapperInterface<RemesaCODTO> {

    void updateRemesaTratada(RemesaCODTO remesa) throws SQLException, GossanMapperException;
}