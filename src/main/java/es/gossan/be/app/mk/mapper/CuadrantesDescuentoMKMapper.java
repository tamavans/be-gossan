package es.gossan.be.app.mk.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.mk.comercial.CuadrantesDescuentoMKDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio CuadrantesDescuentoMK. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface CuadrantesDescuentoMKMapper extends BaseMapperInterface<CuadrantesDescuentoMKDTO> {

    List<String> obtenerPaqueteCuadrante(CuadrantesDescuentoMKDTO dto) throws SQLException, GossanMapperException;

    List<String> obtenerAgrupacionCuadrante(CuadrantesDescuentoMKDTO dto) throws SQLException, GossanMapperException;

    void eliminarPorServicio(CuadrantesDescuentoMKDTO dto) throws SQLException, GossanMapperException;
}