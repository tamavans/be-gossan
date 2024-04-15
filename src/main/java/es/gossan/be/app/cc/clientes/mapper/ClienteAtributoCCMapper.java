package es.gossan.be.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.core.BaseMapperInterface;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;

/** * Contiene las operaciones básicas de la capa de persistencia para el dominio ClienteAtributoCC. * * @author jmsanchezmartagon * */
public interface ClienteAtributoCCMapper extends BaseMapperInterface<ClienteAtributoCCDTO> {

    /**
     * Comprueba si existe el atributo dado un codigo de atributo e id cliente.
     * 
     * @param dto
     *            codAtributo y codCliente
     * @return -1 si no existe, max codSec si existe.
     * @throws SQLException
     * @throws GossanMapperException
     */
    long exists(ClienteAtributoCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * obtiene el listado de atributos (no historico) de un Cliente.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteAtributoCCDTO> obtenerAtributosCliente(ClienteAtributoCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * obtiene el historico de valores de un atributo.
     * 
     * @param dto
     *            sera obligatorio informar el id del cliente y del atributo.
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<ClienteAtributoCCDTO> obtenerHistoricoAtributosCliente(ClienteAtributoCCDTO dto) throws SQLException, GossanMapperException;

    String findMaxValue(ClienteAtributoCCDTO dto) throws SQLException, GossanMapperException;
}