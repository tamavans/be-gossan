package es.gossan.be.app.cl.business;

import es.gossan.be.app.cl.mapper.PantallaCLMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.callcenter.PantallaCLDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPantallaCLBusiness extends IBasicBusiness<PantallaCLDTO, PantallaCLMapper> {

    void deleteAll(Long codAsistente) throws RuleException, BusinessException, ApiException;
}