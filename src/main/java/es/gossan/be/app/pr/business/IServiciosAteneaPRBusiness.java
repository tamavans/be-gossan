package es.gossan.be.app.pr.business;

import java.util.Map;

import es.gossan.be.app.pr.mapper.ServiciosAteneaPRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.pr.ServiciosAteneaPRDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IServiciosAteneaPRBusiness extends IBasicBusiness<ServiciosAteneaPRDTO, ServiciosAteneaPRMapper> {

    Map<Long, ServiciosAteneaPRDTO> mapServicicesByPackage(long codPaquete) throws BusinessException;
}