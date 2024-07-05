package es.gossan.be.app.cl.business;

import es.gossan.be.app.cl.mapper.PantallaCLMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.callcenter.PantallaCLDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPantallaCLBusiness extends IBasicBusiness<PantallaCLDTO, PantallaCLMapper> {

    void deleteAll(Long codAsistente) throws RuleException, BusinessException, ApiException;
}