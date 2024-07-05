package es.gossan.be.app.cc.atributos.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio CATCliente.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface CATClienteMapper extends BaseMapperInterface<CATClienteDTO> {

    /**
     * Busca si existe categoría del cliente.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(CATClienteDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Obtener Categorías de Clientes
     * 
     * @param criteria
     * @return
     * @throws GossanMapperException
     * @throws SQLException
     */
    CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws GossanMapperException, SQLException;

    CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws GossanMapperException, SQLException;
}
