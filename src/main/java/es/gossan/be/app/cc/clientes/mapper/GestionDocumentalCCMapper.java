package es.gossan.be.app.cc.clientes.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.clientes.GestionDocumentalCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio GestionDocumentalCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface GestionDocumentalCCMapper extends BaseMapperInterface<GestionDocumentalCCDTO> {

    List<String> obtenerComboTipos(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

    void cambioCliente(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

    void modificarEstado(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

    List<GestionDocumentalCCDTO> obtenerDocumentosMigracion(GestionDocumentalCCDTO dto) throws SQLException, GossanMapperException;

}