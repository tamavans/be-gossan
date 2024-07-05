package es.gossan.be.app.pr.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.pr.aeat.Libro340PRDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio Libro340PR. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface Libro340PRMapper extends BaseMapperInterface<Libro340PRDTO> {

    Integer consultaSecuencia(Libro340PRDTO dto) throws SQLException, GossanMapperException;

}