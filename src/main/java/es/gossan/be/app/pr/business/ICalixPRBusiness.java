package es.gossan.be.app.pr.business;

import java.util.List;

import es.gossan.be.app.pr.mapper.CalixPRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.pr.CalixPRDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICalixPRBusiness extends IBasicBusiness<CalixPRDTO, CalixPRMapper> {

    List<CalixPRDTO> findByLocalidad(long localidad) throws BusinessException;
}