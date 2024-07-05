package es.gossan.be.app.co.cobros.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.co.cobros.PayLogCODTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio RemesaCO. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PayLogCOMapper extends BaseMapperInterface<PayLogCODTO> {

    Long estado(PayLogCODTO dto) throws GossanMapperException, SQLException;

    PayLogCODTO getByOrder(PayLogCODTO dto) throws GossanMapperException, SQLException;

    Long newOrder() throws GossanMapperException, SQLException;
}