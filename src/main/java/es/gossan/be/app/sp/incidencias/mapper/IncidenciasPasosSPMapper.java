package es.gossan.be.app.sp.incidencias.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio IncidenciasPasosSP. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IncidenciasPasosSPMapper extends BaseMapperInterface<IncidenciasPasosSPDTO> {

    /**
     * avanza la incidencia.
     * 
     * @param dto
     *            objeto a persistir
     */
    void avanzarIncidencia(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * avanza la incidencia e informa un codigo de trabajo.
     * 
     * @param dto
     * @throws GossanMapperException
     * @throws SQLException
     */
    void anvanzarIncidenciaTrabajo(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * devuelve un listado de incidencias por tipo de trabajo.
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IncidenciasPasosSPDTO> obtenerIncidenciasPorTrabajo(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * obtener Histórico
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IncidenciasPasosSPDTO> obtenerHistorico(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * obitne los datos para calendario de asignacion de citas.
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IncidenciasPasosSPDTO> calendarioIncidencias(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * Query que devuelve los objeto de tipo incidenciaspasos para generar las comunicaciones de los adeudos.
     * 
     * @param dto
     *            será obligatorio informar los campos: tipo, estado, trabajo y codasignacion.
     * @return Devuelve el listado de incidencia que cumplen en tipo, estado, trabajo y asignación para generar la comunicación. El resultado
     *         contienen un objeto Incidencia con los datos del cliente.
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IncidenciasPasosSPDTO> obtenerIncidenciasDevolucionesComunicacion(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * Busqueda específica para la pantalla HOME
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IncidenciasPasosSPDTO> find4Home(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * obtiene el codigo máximo de secuencia dada una incidencia.
     * 
     * @param dto
     *            será obligatorio informar el codigo de secuencia
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    Long obtenerCodSecMax(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * obtiener la fecha y el usuario de creación de la incidencia.
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    IncidenciasPasosSPDTO obtenerFechaUsuarioCreacion(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve lo datos del cliente
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    ClienteCCDTO obtenerCliente(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * Devuelve lo datos del abonado
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    AbonadosCCDTO obtenerAbonado(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    /**
     * devuelve el número de incidicencias abiertas desde una fecha determinada, sobre un cliente y de los tipos indicados. Lo usaremos para detectar
     * incicencias de impagos.
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    Long incidenciasAbiertasImpagados(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    IncidenciasPasosSPDTO getHeavyTextField(IncidenciasPasosSPDTO dto) throws GossanMapperException, SQLException;

    Long erasable(IncidenciasPasosSPDTO criteria) throws GossanMapperException, SQLException;

    Date maxFecIntroduccion() throws GossanMapperException, SQLException;

    Date minFecIntroduccion() throws GossanMapperException, SQLException;

}