package es.gossan.be.app.sp.incidencias.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.ResultadoFinalSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ResultadoFinalSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ResultadoFinalSPMapper extends BaseMapperInterface<ResultadoFinalSPDTO> {

    Long existe(ResultadoFinalSPDTO dto) throws GossanMapperException, SQLException;

    Integer erasable(ResultadoFinalSPDTO criteria) throws GossanMapperException, SQLException;
}