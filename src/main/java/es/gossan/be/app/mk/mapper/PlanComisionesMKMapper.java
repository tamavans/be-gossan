package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.PlanComisionesMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PlanComisionesMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PlanComisionesMKMapper extends BaseMapperInterface<PlanComisionesMKDTO> {

    Integer enUso(PlanComisionesMKDTO dto) throws GossanMapperException, SQLException;
}