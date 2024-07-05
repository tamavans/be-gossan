package es.gossan.be.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio DireccionClienteCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface DireccionClienteCCMapper extends BaseMapperInterface<DireccionClienteCCDTO> {

    List<Long> buscarDireccionUnica(DireccionClienteCCDTO dto) throws SQLException, GossanMapperException;

    Long tieneTipoDireccion(DireccionClienteCCDTO dto) throws SQLException, GossanMapperException;
}