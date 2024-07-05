package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.CiclosBIDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio ConceptosBI.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface CiclosBIMapper extends BaseMapperInterface<CiclosBIDTO> {

    Long validarBorrado(CiclosBIDTO dto) throws SQLException, GossanMapperException;

}
