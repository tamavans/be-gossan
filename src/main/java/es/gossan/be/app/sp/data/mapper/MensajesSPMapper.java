package es.gossan.be.app.sp.data.mapper;

import java.sql.SQLException;

import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.common.dto.app.sp.incidencias.MensajesSPDTO;

/**
 * Contiene las operaciones básicas de la capa de persistencia para el dominio EstadosSP.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface MensajesSPMapper extends BaseMapperInterface<MensajesSPDTO> {

    /**
     * Busca si existe otro estado en el sistema con el mismo nombre.
     * 
     * @param criteria
     *            criterios, informar el nombre.
     * @return 1 si exsite, 0 no existe.
     * @throws GossanMapperException
     * @throws SQLException
     */
    Integer exists(MensajesSPDTO criteria) throws GossanMapperException, SQLException;

}
