package es.gossan.be.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RemesaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ReferenciasRemesaCOMapper extends BaseMapperInterface<ReferenciasRemesaCODTO> {
    void actualizarCuenta(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    int tipoCliente(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    void eliminarMandato(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;

    int actualizaMandato(ReferenciasRemesaCODTO dto) throws SQLException, GossanMapperException;
}