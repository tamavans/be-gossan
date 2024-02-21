package es.gossan.be.app.ge.direccion.mapper;

import java.sql.SQLException;

import es.gossan.be.core.BaseMapperInterface;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio TipoCalleCC.
 * 
 * @author jmsanchezmartagon
 **/
public interface TipoCalleCCMapper extends BaseMapperInterface<TipoCalleCCDTO> {
    Long exists(TipoCalleCCDTO criteria) throws GossanMapperException, SQLException;

    Long erasable(TipoCalleCCDTO dto) throws GossanMapperException, SQLException;
}