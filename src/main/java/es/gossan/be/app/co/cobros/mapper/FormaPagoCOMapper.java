package es.gossan.be.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.FormaPagoCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio FormaPagoCO.
 * 
 * @author jmsanchezmartagon *
 */
public interface FormaPagoCOMapper extends BaseMapperInterface<FormaPagoCODTO> {

    Long erasable(FormaPagoCODTO dto) throws GossanMapperException, SQLException;
}