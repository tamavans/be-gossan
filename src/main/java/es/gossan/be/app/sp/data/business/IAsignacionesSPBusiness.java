package es.gossan.be.app.sp.data.business;

import java.sql.SQLException;
import java.util.List;

import es.gossan.be.app.sp.data.mapper.AsignacionesSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.GossanMapperException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesSPDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IAsignacionesSPBusiness extends IBasicBusiness<AsignacionesSPDTO, AsignacionesSPMapper> {

    /**
     * Obtiene todos los posibles responsables de la tabla
     * 
     * @param criteria
     *            permite eliminar el elemento seleccionado si lo hubiese.
     * @return listado de posibles responsables.
     * @throws GossanMapperException
     * @throws SQLException
     */
    List<AsignacionesSPDTO> getComboManager(AsignacionesSPDTO criteria) throws RuleException, BusinessException;

    List<AsignacionesSPDTO> obtenerAsignacionesIncidencias(AsignacionesSPDTO dto) throws BusinessException, ApiException;

}
