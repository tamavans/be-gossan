package es.gossan.be.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.be.core.BaseMapperInterface;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;
import es.gossan.kernel.core.exceptions.GossanMapperException;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio AsignacionesUsuariosDTO.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface AsignacionesUsuariosSPMapper extends BaseMapperInterface<AsignacionesUsuariosSPDTO> {
    Integer exists(AsignacionesUsuariosSPDTO criteria) throws GossanMapperException, SQLException;
}
