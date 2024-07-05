package es.gossan.be.app.ra.tarificacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.tarificacion.AsigImportesRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AsigImportesRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface AsigImportesRAMapper extends BaseMapperInterface<AsigImportesRADTO> {

    List<AsigImportesRADTO> findExportar(AsigImportesRADTO dto) throws GossanMapperException, SQLException;
}