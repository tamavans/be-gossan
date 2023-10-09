package es.gossan.be.app.co.cobros.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.dto.app.co.cobros.IntroCarteraCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICollectionCOBusiness {

    /**
     * Desaplica un pago.
     * 
     * @param dto
     * @return
     * @throws RuleException
     *             , BusinessException
     * @throws ApiException
     */
    Integer bfnDesAplicarPago(final CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    Long desaplicarPago(CollectionsCODTO dto, boolean validarBloqueoCliente) throws BusinessException, RuleException, ApiException;

    /**
     * traducción del pl bfnDesAplicarPagoDevolucion(v_cod_intro_cartera IN NUMBER, v_cod_causa IN NUMBER, v_nom_fichero in varchar2, v_nom_fecha in
     * varchar2)
     * 
     * @param dto
     * @return
     * @throws BusinessException
     */
    int desaplicarPagoDevolucion(IntroCarteraCODTO dto, Double cargoPorDevolucion) throws BusinessException;

    void desaplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    Integer desaplicarFacturaAbono(CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    /**
     * Refinancia la deuda
     * 
     * @param dto
     * @return
     * @throws RuleException
     *             , BusinessException
     */
    Double refinanciarDeuda(final CollectionsCODTO dto) throws BusinessException, RuleException;

    /**
     * Ajuste interno o pago manual
     * 
     * @param dto
     * @return
     * @throws RuleException
     *             , BusinessException
     * @throws ApiException
     */
    Integer vfnPagos(final CollectionsCODTO dto) throws BusinessException, RuleException, ApiException;

    Long ingresoACuenta(CollectionsCODTO dtoCO) throws BusinessException, RuleException, ApiException;

    Double amortizar(CollectionsCODTO dtoCO) throws BusinessException;
}