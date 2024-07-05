package es.gossan.be.app.cc.almacen.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.almacen.IVCTOCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IVCTOCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IVCTOCCMapper extends BaseMapperInterface<IVCTOCCDTO> {

    Integer consultaReferencia(IVCTOCCDTO dto) throws SQLException, GossanMapperException;

    Integer enUso(IVCTOCCDTO dto) throws SQLException, GossanMapperException;

    Integer equiposDisponibles() throws SQLException, GossanMapperException;

    List<IVCTOCCDTO> findAvailable(IVCTOCCDTO dto) throws SQLException, GossanMapperException;
}