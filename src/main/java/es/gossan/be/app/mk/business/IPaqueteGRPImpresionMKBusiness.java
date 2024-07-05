package es.gossan.be.app.mk.business;

import es.gossan.be.app.mk.mapper.PaqueteGRPImpresionMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPaqueteGRPImpresionMKBusiness extends IBasicBusiness<PaqueteGRPImpresionMKDTO, PaqueteGRPImpresionMKMapper> {

    void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws BusinessException;
}