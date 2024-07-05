package es.gossan.be.app.cc.almacen.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio IVAlmacenCCDTO.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IVArticulosCCMapper extends BaseMapperInterface<IVArticulosCCDTO> {

    /**
     * Busca si existe el elemento en el sistema.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(IVArticulosCCDTO criteria) throws GossanMapperException, SQLException;

    /**
     * @return listado de articulos para combo
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<IVArticulosCCDTO> getComboAll() throws GossanMapperException, SQLException;

    Integer existsMarcaModelo(IVArticulosCCDTO criteria) throws GossanMapperException, SQLException;

    IVArticulosCCDTO buscarPorConcepto(IVArticulosCCDTO dto) throws GossanMapperException, SQLException;

    List<IVArticulosCCDTO> findArticuloMarcaModelo(IVArticulosCCDTO dto) throws GossanMapperException, SQLException;

    Integer enUso(IVArticulosCCDTO criteria) throws GossanMapperException, SQLException;

    IVArticulosCCDTO getByIdMin(IVArticulosCCDTO dto) throws GossanMapperException, SQLException;

}
