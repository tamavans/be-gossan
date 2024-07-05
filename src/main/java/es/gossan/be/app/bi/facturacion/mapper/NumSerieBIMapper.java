package es.gossan.be.app.bi.facturacion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.bi.facturacion.NumSerieBIDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio ConceptosBI.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface NumSerieBIMapper extends BaseMapperInterface<NumSerieBIDTO> {

    Long exists(NumSerieBIDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(NumSerieBIDTO criteria) throws GossanMapperException, SQLException;

}
