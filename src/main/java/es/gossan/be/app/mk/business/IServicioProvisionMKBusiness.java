package es.gossan.be.app.mk.business;

import java.util.List;

import es.gossan.be.app.mk.mapper.ServicioProvisionMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.mk.comercial.ServicioProvisionMKDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IServicioProvisionMKBusiness extends IBasicBusiness<ServicioProvisionMKDTO, ServicioProvisionMKMapper> {

    List<ServicioProvisionMKDTO> findByPaquetes(ServicioProvisionMKDTO list) throws BusinessException;
}