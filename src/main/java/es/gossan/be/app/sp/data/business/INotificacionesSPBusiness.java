package es.gossan.be.app.sp.data.business;

import es.gossan.be.app.sp.data.mapper.NotificacionesSPMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.sp.incidencias.NotificacionesSPDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface INotificacionesSPBusiness extends IBasicBusiness<NotificacionesSPDTO, NotificacionesSPMapper> {

    NotificacionesSPDTO obtenerNotificacion(NotificacionesSPDTO dto) throws BusinessException;

}
