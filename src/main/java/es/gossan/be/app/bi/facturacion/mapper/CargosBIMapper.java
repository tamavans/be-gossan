package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.CargosBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CargosBI. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CargosBIMapper extends BaseMapperInterface<CargosBIDTO> {

    int rehabilitarAbonadoCargos(CargosBIDTO dto) throws SQLException, GossanMapperException;

    int cambiarAbonadoCliente(CargosBIDTO dto) throws SQLException, GossanMapperException;
}