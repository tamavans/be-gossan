package es.gossan.be.app.sp.incidencias.business;

import es.gossan.be.app.sp.incidencias.mapper.IncidenciasAsignacionesSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasAsignacionesSPDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IIncidenciasAsignacionesSPBusiness extends IBasicBusiness<IncidenciasAsignacionesSPDTO, IncidenciasAsignacionesSPMapper> {

    void actualizarIncidenciasAsignaciones(IncidenciasAsignacionesSPDTO dto) throws BusinessException;

    void deleteIncidencia(long id) throws BusinessException;
}