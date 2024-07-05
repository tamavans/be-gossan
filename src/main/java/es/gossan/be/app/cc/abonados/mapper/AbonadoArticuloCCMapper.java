package es.gossan.be.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.abonados.AbonadoArticuloCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadoArticuloCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadoArticuloCCMapper extends BaseMapperInterface<AbonadoArticuloCCDTO> {

    /**
     * 
     * @param abonado
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    long existeAbonadoArticulo(AbonadoArticuloCCDTO abonado) throws SQLException, GossanMapperException;

    void actualizarProcesoEnvio(AbonadoArticuloCCDTO abonado) throws SQLException, GossanMapperException;

    List<AbonadoArticuloCCDTO> obtenerMacClientes(AbonadoArticuloCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoArticuloCCDTO> obtenerArticulosInstalados(AbonadoArticuloCCDTO dto) throws SQLException, GossanMapperException;

}