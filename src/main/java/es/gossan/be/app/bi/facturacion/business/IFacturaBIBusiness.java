package es.gossan.be.app.bi.facturacion.business;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.be.app.bi.facturacion.mapper.FacturaBIMapper;
import es.gossan.be.app.cc.log.business.ILogCCBusiness;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ClientesBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaConceptoBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaBIBusiness extends IBasicBusiness<FacturaBIDTO, FacturaBIMapper> {

    /**
     * Devuelve el numero de ejecución.
     * 
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    Long numEjecucion() throws RuleException, BusinessException;

    Long facturasProcesadas(FacturaBIDTO dto) throws BusinessException;

    void actualizarPorDatosActuales(FacturaBIDTO dto) throws BusinessException;

    void modificarFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * modifica los datos de la factura pero no conceptos.
     * 
     * @param dto
     * @throws BusinessException
     * @throws RuleException
     * @throws ApiException
     */
    void modificarDatosFactura(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    Long obtenerTipoDocumento(FacturaBIDTO dto) throws BusinessException;

    void deleteAbono(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    FacturaBIDTO findHeader(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> obtenerAbonos(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> obtenerFacturaPorPeriodo(FacturaBIDTO dto) throws BusinessException;

    void actualizarPasoACobros(FacturaBIDTO dto) throws BusinessException;

    void pagar(FacturaBIDTO dto) throws BusinessException, RuleException;

    void pagar(FacturaBIDTO dto, CodigoProcesoPagoEnum modoPago, String descripcion) throws BusinessException, RuleException;

    void pasoACobros(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws BusinessException;

    Boolean validarDescargaFactura(FacturaBIDTO dto) throws BusinessException;

    Long facturasEnCobroPorPeriodo(FacturaBIDTO dto) throws BusinessException;

    Long facturasEnRemesas(FacturaBIDTO dto) throws BusinessException;

    Long facturasCanceladas(FacturaBIDTO dto) throws BusinessException;

    void cambioCliente(FacturaBIDTO factura, ClienteCCDTO cliente) throws BusinessException, RuleException, ApiException;

    List<FacturaBIDTO> facturasFormatoM340(FacturaBIDTO dto) throws BusinessException;

    void actualizarFacturasFormatoM340(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> facturasFormatoSII(FacturaBIDTO dto) throws BusinessException;

    Long totalFacturasFormatoSII(FacturaBIDTO dto) throws BusinessException;

    int actualizarFacturasLibroIva(FacturaBIDTO dto) throws BusinessException;

    boolean comprobarEstadoProceso();

    void arrancarProceso() throws RuleException;

    // recupera el cliente, crear la factura y llama crearFActuras
    Long crearFactura(ClientesBIDTO cliente, List<FacturaConceptoBIDTO> fconceptos, ILogCCBusiness.OPERACION operacion)
            throws BusinessException, RuleException, ApiException;

    Long crearFactura(ClientesBIDTO dto, FacturaBIDTO factura, List<FacturaConceptoBIDTO> fconceptos, ILogCCBusiness.OPERACION operacion)
            throws BusinessException, RuleException, ApiException;

    Long crearAbono(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

    Long pasoProformaInmediata(FacturaBIDTO factura) throws BusinessException, RuleException, ApiException;

    void pasoACobrosAbono(FacturaBIDTO dto) throws BusinessException, ApiException;

    boolean facturacionCiclica(FacturaBIDTO factura, boolean simulacion) throws BusinessException, ApiException;

    boolean isActiveProcFacturacion();

    boolean isActiveProcCobro();

    FacturaBIDTO totalesFacturas(FacturaBIDTO dto) throws BusinessException;

    void actualizarObservaciones(FacturaBIDTO dto) throws RuleException, BusinessException;

    void actualizarFechaEnvio(FacturaBIDTO dto) throws RuleException, BusinessException;

    void deshacerPasoACobro(FacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

    byte[] imprime(FacturaBIDTO factura, int origenPeticion) throws BusinessException, RuleException;

    void deshacerPasoACobro(FacturaBIDTO dto, boolean saltarBloqueoCliente) throws BusinessException, RuleException, ApiException;

    void pasoACobros(FacturaBIDTO dto, Date fechaGeneracion) throws BusinessException, RuleException, ApiException;

    boolean facturacionCiclicaMultiProceso(FacturaBIDTO factura, boolean simulacion) throws BusinessException, ApiException;

    byte[] imprimeElectronica(FacturaBIDTO factura) throws BusinessException, RuleException;

    void pararProceso() throws RuleException;

}