package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio PaqueteServicioMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PaqueteGRPImpresionMKMapper extends BaseMapperInterface<PaqueteGRPImpresionMKDTO> {

    void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws SQLException, GossanMapperException;
}