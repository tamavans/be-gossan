package es.gossan.be.app.sp.pda.mapper;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.pda.GeoPositionPDASPDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio GeoPositionPDASP. * *
 * 
 * * @author jmsanchezmartagon *
 */
public interface GeoPositionPDASPMapper extends BaseMapperInterface<GeoPositionPDASPDTO> {

    List<Date> comboFecha(GeoPositionPDASPDTO dto) throws GossanMapperException, SQLException;

    List<GeoPositionPDASPDTO> obtenerPosicionTecnicos() throws GossanMapperException, SQLException;
}