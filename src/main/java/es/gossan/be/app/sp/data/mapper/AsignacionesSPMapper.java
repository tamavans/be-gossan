package es.gossan.be.app.sp.data.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio AsignacionesSP.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface AsignacionesSPMapper extends BaseMapperInterface<AsignacionesSPDTO> {

    /**
     * Busca si existe otro tipo con el mismo nombre en el sistema
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(AsignacionesSPDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Obtiene todos los posibles responsables de la tabla
     * 
     * @param criteria
     *            permite eliminar el elemento seleccionado si lo hubiese.
     * @return listado de posibles responsables.
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<AsignacionesSPDTO> getComboManager(AsignacionesSPDTO criteria) throws GossanMapperException, SQLException;

    List<AsignacionesSPDTO> obtenerAsignacionesIncidencias(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoAccionAsistente(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoIncidenciaAsistente(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoIncidencia(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoPlanIncidencia(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoGeoPosition(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

    Long asignadoPaqueteIncidencia(AsignacionesSPDTO dto) throws GossanMapperException, SQLException;

}
