package es.gossan.be.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.PrioridadesSPDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio PrioridadesSP.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface PrioridadesSPMapper extends BaseMapperInterface<PrioridadesSPDTO> {

    /**
     * Busca si existe otro estado en el sistema con el mismo nombre.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(PrioridadesSPDTO criteria) throws GossanMapperException, SQLException;

    Integer erasable(PrioridadesSPDTO criteria) throws GossanMapperException, SQLException;
}
