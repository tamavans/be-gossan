package es.gossan.be.app.cc.abonados.mapper;

import java.sql.SQLException;
import java.util.List;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.cc.abonados.AbonadoAtributoCCDTO;

/**
 * * Contiene las operaciones básicas de la capa de persistencia para el dominio AbonadoAtributoCC.
 * 
 * @author jmsanchezmartagon *
 */
public interface AbonadoAtributoCCMapper extends BaseMapperInterface<AbonadoAtributoCCDTO> {

    /**
     * Comprueba si existe el atributo dado un codigo de atributo e id abonado.
     * 
     * @param dto
     *            codAtributo y codAbonado
     * @return -1 si no existe, max codSec si existe.
     * @throws SQLException
     * @throws GossanMapperException
     */
    long exists(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * obtiene el listado de atributos (no historico) de un abonado.
     * 
     * @param dto
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoAtributoCCDTO> obtenerAtributosAbonado(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

    /**
     * obtiene el historico de valores de un atributo.
     * 
     * @param dto
     *            sera obligatorio informar el id del abonado y del atributo.
     * @return
     * @throws SQLException
     * @throws GossanMapperException
     */
    List<AbonadoAtributoCCDTO> obtenerHistoricoAtributosAbonado(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

    List<AbonadoAtributoCCDTO> obtenerContratosPortabilidadesMasMovil(AbonadoAtributoCCDTO dto) throws SQLException, GossanMapperException;

}