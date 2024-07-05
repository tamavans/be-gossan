package es.gossan.be.app.cc.almacen.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.almacen.IVCATArticulosCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio IVAlmacenCCDTO.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IVCATArticulosCCMapper extends BaseMapperInterface<IVCATArticulosCCDTO> {

    long exists(IVCATArticulosCCDTO dto) throws SQLException, GossanMapperException;

    long isUsed(IVCATArticulosCCDTO dto) throws SQLException, GossanMapperException;

}
