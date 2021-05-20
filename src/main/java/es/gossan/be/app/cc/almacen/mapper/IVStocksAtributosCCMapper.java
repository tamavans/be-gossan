package es.gossan.be.app.cc.almacen.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.core.BaseMapperInterface;
import es.gossan.be.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio IVStocksAtributosCC.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IVStocksAtributosCCMapper extends BaseMapperInterface<IVStocksAtributosCCDTO> {

    /**
     * Localiza todos los equipos libres para un articulo.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<IVStocksAtributosCCDTO> findByArticulo(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Obtener el código máximo de secuencia para su posterior actualización en el movimiento de almacen a almacen
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    void updateAlmacenAlmacen(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * Realiza la busqueda y devuelve txtTErminal del abonado
     * 
     * @param dto
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<IVStocksAtributosCCDTO> findWithAbonado(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

    List<IVStocksAtributosCCDTO> obtenerTelefonos(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;

    List<IVStocksAtributosCCDTO> findReferencia(IVStocksAtributosCCDTO dto) throws SQLException, GossanMapperException;
}
