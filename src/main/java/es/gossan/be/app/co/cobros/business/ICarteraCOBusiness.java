package es.gossan.be.app.co.cobros.business;

import java.util.List;

import es.gossan.be.app.co.cobros.dto.CarteraUpdatePayInfoDTO;
import es.gossan.be.app.co.cobros.mapper.CarteraCOMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICarteraCOBusiness extends IBasicBusiness<CarteraCODTO, CarteraCOMapper> {
    /**
     * Devuelve un lisatdo de deduda, cliente, titular
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    List<CarteraCODTO> findCSBExtraordinario(CarteraCODTO dto) throws BusinessException;

    /**
     * Actualiza el indicador indRemesaExpress
     * 
     * @param dto
     * @throws BusinessException
     */
    void updateCSBExtra(List<CarteraCODTO> dtos) throws BusinessException;

    /**
     * Devuelve la deuda total del cliente.
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    Double deudaTotalCliente(CarteraCODTO dto) throws BusinessException;

    /**
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    Double obtenerImporteClienteCartera(CarteraCODTO dto) throws BusinessException;

    void updateDevolucion(CarteraCODTO dto) throws BusinessException;

    void deleteByIntroCartera(CarteraCODTO dto) throws BusinessException;

    void updateCambioFactura(CarteraCODTO dto) throws BusinessException;

    void updateImporte(CarteraCODTO dto) throws BusinessException;

    List<CarteraCODTO> obtenerDatosPago(CarteraCODTO dto) throws BusinessException;

    Long obtenerIdentificadorRefinanciacion() throws BusinessException;

    Long existeEnCarteraPorNumFactInterno(CarteraCODTO dto) throws BusinessException;

    List<CarteraCODTO> obtenerAbonoCarteraPorIDFactura(CarteraCODTO dto) throws BusinessException;

    List<CarteraCODTO> obtenerAbonoCarteraPorCliente(CarteraCODTO dto) throws BusinessException;

    List<CarteraCODTO> obtenerDarkSideCarteraPorCliente(CarteraCODTO dto) throws BusinessException;

    List<CarteraCODTO> sepa(CarteraCODTO dto) throws BusinessException;

    List<CarteraCODTO> cargoEnTarjeta(CarteraCODTO dto) throws BusinessException;

    void updateFechaGeneracionCartera(CarteraCODTO dto) throws BusinessException;

    void addCargo(CarteraCODTO dto) throws BusinessException;

    List<CarteraCODTO> remesaStripe(CarteraCODTO dto) throws BusinessException;

    void cambiarSistemaPago(CarteraCODTO dto) throws BusinessException, RuleException, ApiException;

    void changeIBAN(CarteraUpdatePayInfoDTO dto) throws BusinessException;

    void changeFormaPago(CarteraUpdatePayInfoDTO dto) throws BusinessException;
}