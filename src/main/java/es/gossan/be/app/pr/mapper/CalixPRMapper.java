package es.gossan.be.app.pr.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.pr.CalixPRDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AccionesProgramadasPR. *
 * 
 * * @author jmsanchezmartagon *
 */
public interface CalixPRMapper extends BaseMapperInterface<CalixPRDTO> {

    List<CalixPRDTO> findByLocalidad(CalixPRDTO dto) throws SQLException, GossanMapperException;
}