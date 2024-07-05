package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.PaqueteServicioMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PaqueteServicioMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaqueteServicioMKMapper extends BaseMapperInterface<PaqueteServicioMKDTO> {

    Long existe(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void actualizarRegistroAnterior(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void borrarPorPaquete(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    void borrarPorPaqueteServicio(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;

    List<PaqueteServicioMKDTO> findByAbonadoPackages(PaqueteServicioMKDTO dto) throws SQLException, GossanMapperException;
}