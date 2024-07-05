package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio GRPServicioConcepto. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface GRPServicioConceptoMapper extends BaseMapperInterface<GRPServicioConceptoDTO> {

    List<GRPServicioConceptoDTO> obtenerIntervalo(GRPServicioConceptoDTO dto) throws SQLException, GossanMapperException;

    void actualizarUltima(GRPServicioConceptoDTO dto) throws SQLException, GossanMapperException;
}