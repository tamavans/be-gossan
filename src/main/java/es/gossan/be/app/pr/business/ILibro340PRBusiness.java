package es.gossan.be.app.pr.business;

import es.gossan.be.app.pr.mapper.Libro340PRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.pr.aeat.Libro340PRDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ILibro340PRBusiness extends IBasicBusiness<Libro340PRDTO, Libro340PRMapper> {

    Integer consultaSecuencia(Libro340PRDTO dto) throws BusinessException;
}