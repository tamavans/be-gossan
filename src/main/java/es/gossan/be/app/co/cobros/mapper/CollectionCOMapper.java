package es.gossan.be.app.co.cobros.mapper;

import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CarteraCO. * *
 * 
 * @author jmsanchezmartagon *
 */
@Deprecated
public interface CollectionCOMapper {

    /**
     * Desaplica un pago.
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     */
    @Deprecated
    Integer bfnDesAplicarPago(final CollectionsCODTO dto) throws GossanMapperException;

    /**
     * Refinancia la deuda
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     */
    @Deprecated
    Double refinanciarDeuda(final CollectionsCODTO dto) throws GossanMapperException;

    /**
     * Ajuste interno o pago manual
     * 
     * @param dto
     * @return
     * @throws GossanMapperException
     */
    @Deprecated
    Integer vfnPagos(final CollectionsCODTO dto) throws GossanMapperException;

    /**
     * Paso a cobros
     * 
     * @param dto
     * @throws GossanMapperException
     */
    @Deprecated
    void bfnPasoACobros(final CollectionsCODTO dto) throws GossanMapperException;
}