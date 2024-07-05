package es.gossan.be.app.ge.direccion.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ge.direccion.CallCallesCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CallCallesCC.
 * 
 * @author jmsanchezmartagon
 */
public interface CallCallesCCMapper extends BaseMapperInterface<CallCallesCCDTO> {

    Long nombreUnico(CallCallesCCDTO dto) throws SQLException, GossanMapperException;
}