package es.gossan.be.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.EstadosSPDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio EstadosSP.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface EstadosSPMapper extends BaseMapperInterface<EstadosSPDTO> {

    /**
     * Busca si existe otro estado en el sistema con el mismo nombre.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(EstadosSPDTO criteria) throws GossanMapperException, SQLException;

    /**
     * Comprueba la resctricción de integrida 0 se cumple, en otro caso no.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 0 no existe por tanto se puede borrar, 1 existen elementos no cumple la restricción de integridad.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer erasable(EstadosSPDTO criteria) throws GossanMapperException, SQLException;

}
