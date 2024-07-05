package es.gossan.be.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.ClienteAtributoCCDTO;

public interface ClienteAtributoCCMapper extends BaseMapperInterface<ClienteAtributoCCDTO> {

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