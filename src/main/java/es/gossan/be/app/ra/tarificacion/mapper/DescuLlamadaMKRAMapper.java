package es.gossan.be.app.ra.tarificacion.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ra.tarificacion.DescuLlamadaMKRADTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio DescuLlamadaMKRA. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface DescuLlamadaMKRAMapper extends BaseMapperInterface<DescuLlamadaMKRADTO> {

    List<String> obtenerPrefijos() throws SQLException, GossanMapperException;
}