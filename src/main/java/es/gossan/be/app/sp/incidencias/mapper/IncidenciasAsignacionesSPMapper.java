package es.gossan.be.app.sp.incidencias.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IncidenciasAsignacionesSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IncidenciasAsignacionesSPMapper extends BaseMapperInterface<IncidenciasAsignacionesSPDTO> {

    void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    void deleteIncidencia(long id) throws GossanMapperException, SQLException;
}