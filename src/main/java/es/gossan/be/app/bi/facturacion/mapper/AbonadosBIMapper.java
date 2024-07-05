package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.AbonadosBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadosBIMapper extends BaseMapperInterface<AbonadosBIDTO> {

    void modificarFacturaInmediata(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void cambiarAbonadoCliente(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void baja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void deletePostBajaLogica(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long consultaAbonadoVigenteFecBaja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long maxCodSec(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void modificarFechaHasta(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void anularBaja(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long versiones(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    Long facturado(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorDesinstalacion(AbonadosBIDTO dto) throws SQLException, GossanMapperException;

    void eliminarAbonadosDescTarif(AbonadosBIDTO dto) throws SQLException, GossanMapperException;
}