package es.gossan.be.app.cc.almacen.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.almacen.IVProveedorCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio IVProveedorCC.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IVProveedorCCMapper extends BaseMapperInterface<IVProveedorCCDTO> {

    /**
     * Busca si existe el elemento en el sistema.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     */
    Integer exists(IVProveedorCCDTO criteria) throws GossanMapperException, SQLException;

    Integer enUso(IVProveedorCCDTO dto) throws GossanMapperException, SQLException;

}
