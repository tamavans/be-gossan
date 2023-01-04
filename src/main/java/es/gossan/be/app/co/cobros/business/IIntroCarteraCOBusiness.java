package es.gossan.be.app.co.cobros.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.app.co.cobros.mapper.IntroCarteraCOMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIntroCarteraCOBusiness extends IBasicBusiness<IntroCarteraCODTO, IntroCarteraCOMapper> {

    /**
     * Obtiene los códigos de incidencia para un numFactInterno
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<IntroCarteraCODTO> obtenerCodIncidencias(IntroCarteraCODTO dto) throws BusinessException;

    /**
     * dado el codigo interno de la factura devuelve el importe del pago junto con el codigo de cliente y el numero de factura
     * 
     * @param dto
     *            dto.factura.id será obligatorio.
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IntroCarteraCODTO> obtenerDatosPago(IntroCarteraCODTO dto) throws BusinessException;

    /**
     * Actualiza el codIncidencia
     * 
     * @param dto
     * @throws BusinessException
     */
    void updateIncidencia(IntroCarteraCODTO dto) throws BusinessException;

    Long obtenerIndDesaplicado(IntroCarteraCODTO dto) throws BusinessException;

    void updateIntroCarteraDesplicar(IntroCarteraCODTO dto) throws BusinessException;

    /**
     * Asigna la caja a la que pertenece le cobro.
     * 
     * @param dto
     * @throws BusinessException
     */
    void actualizarCaja(IntroCarteraCODTO dto) throws BusinessException;

    List<IntroCarteraCODTO> obtenerDatosDesaplicarPago(IntroCarteraCODTO dto) throws BusinessException;

    List<Double> obtenerImporteIncidencia(IntroCarteraCODTO dto) throws BusinessException;

    void updateCambioFactura(IntroCarteraCODTO dto) throws BusinessException;

    void updateRefinanciacion(IntroCarteraCODTO dto) throws BusinessException;

    void addCargo(IntroCarteraCODTO dto) throws BusinessException;

    void fixTxtObsDesaplicado(IntroCarteraCODTO dto) throws BusinessException;

    Long totalMovimientos() throws BusinessException;

    List<IntroCarteraCODTO> findPagoRemesa(IntroCarteraCODTO dto) throws BusinessException;

}