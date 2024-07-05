package es.gossan.be.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.ClienteFacturasCCDTO;

/** * Contiene las operaciones básicas de la capa de persistencia para el dominio ClienteFacturasCC. * * @author jmsanchezmartagon * */
public interface ClienteFacturasCCMapper extends BaseMapperInterface<ClienteFacturasCCDTO> {

    List<String> validarDelete(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long validarExisteCoRefRemesa(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long validarExisteCliente(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;

    Long seUsaEnOtrasFormasDePago(ClienteFacturasCCDTO dto) throws GossanMapperException, SQLException;
}