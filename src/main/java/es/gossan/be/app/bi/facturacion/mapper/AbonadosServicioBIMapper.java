package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.AbonadosServicioBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosSservicioBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadosServicioBIMapper extends BaseMapperInterface<AbonadosServicioBIDTO> {

    /**
     * busca abonado servicios sin tener en cuenta el codsec
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadosServicioBIDTO> findSinCodSec(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    /**
     * Devuelve el listado de servicio por tipofacturación último codsec.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadosServicioBIDTO> serviciosParaRehabilitar(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorAbonado(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void updateRehabilitacionProrrateo(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void deleteServiciosNoVinculados(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    List<AbonadosServicioBIDTO> findCCMatch(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarSuspensionesVigenteYFuturas(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    void cerrarSuspension(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;

    Integer solapeDeFechasGenerico(AbonadosServicioBIDTO dto) throws SQLException, GossanMapperException;
}