package es.gossan.be.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.common.dto.app.cc.abonados.AbonadoServicioCCDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio abonadoServicioCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadoServicioCCMapper extends BaseMapperInterface<AbonadoServicioCCDTO> {

    /**
     * Obtiene todos los servicios vigentes para un abonado.
     * 
     * @param dto
     * @return
     */
    List<AbonadoServicioCCDTO> obtenerServiciosVigentesAbonados(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * 
     * @param abonado
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    long exsteAbonadoServicio(AbonadoServicioCCDTO abonado) throws SQLException, GossanMapperException;

    /**
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoServicioCCDTO> obtenerSuspensiones(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Obtiene el listado de servicios en base a IND_FACTURACION 0 = mensual , 1 = alta
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoServicioCCDTO> serviciosParaRehabilitar(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve todos los servicios contratados por un abonado.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoServicioCCDTO> obtenerTodosPorAbonado(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long validarBonificaionOnly(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    void deleteServiciosNoVinculados(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    void deleteServicioAbonado(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    Long obtenerCiclosPendientes(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoServicioCCDTO> findBasic(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoServicioCCDTO> findRequiredServices(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    void eliminarSuspensionesVigenteYFuturas(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    void cerrarSuspension(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    Integer solapeDeFechasGenerico(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

    AbonadoServicioCCDTO getByIdSuspension(AbonadoServicioCCDTO dto) throws SQLException, GossanMapperException;

}