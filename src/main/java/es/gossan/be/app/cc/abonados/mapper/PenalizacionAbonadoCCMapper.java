package es.gossan.be.app.cc.abonados.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.abonados.PenalizacionAbonadoCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadosDescTarifCC. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface PenalizacionAbonadoCCMapper extends BaseMapperInterface<PenalizacionAbonadoCCDTO> {

    Long exists(PenalizacionAbonadoCCDTO dto) throws SQLException, GossanMapperException;

}