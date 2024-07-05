package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaBIDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio ZonaImpositivaBI. *
 * 
 * * @author jmsanchezmartagon *
 */
public interface ZonaImpositivaBIMapper extends BaseMapperInterface<ZonaImpositivaBIDTO> {

    List<ZonaImpositivaBIDTO> obtenerZonaImpositivaDefault() throws GossanMapperException, SQLException;
}