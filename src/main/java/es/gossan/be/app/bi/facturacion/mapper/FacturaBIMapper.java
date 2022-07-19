package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.core.BaseMapperInterface;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FacturaBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface FacturaBIMapper extends BaseMapperInterface<FacturaBIDTO> {

    /**
     * Devuelve el numero de ejecución.
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long numEjecucion() throws SQLException, GossanMapperException;

    Long facturasProcesadas(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarPorDatosActuales(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    // los abonos usan esta opción, no se permitirá otro cambio q no sea estos
    void actualizarDatosFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long obtenerTipoDocumento(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    FacturaBIDTO findHeader(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> obtenerAbonos(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> obtenerFacturaPorPeriodo(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarPasoACobros(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long validarDescargaFactura(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long facturasEnCobroPorPeriodo(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long facturasEnRemesas(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long facturasCanceladas(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarCambioCliente(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> facturasFormatoM340(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarFacturasFormatoM340(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    List<FacturaBIDTO> facturasFormatoSII(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long totalFacturasFormatoSII(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    int actualizarFacturasLibroIva(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    FacturaBIDTO totalesFacturas(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarObservaciones(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    void actualizarFechaEnvio(FacturaBIDTO dto) throws SQLException, GossanMapperException;

    Long existe(FacturaBIDTO dto) throws SQLException, GossanMapperException;
}