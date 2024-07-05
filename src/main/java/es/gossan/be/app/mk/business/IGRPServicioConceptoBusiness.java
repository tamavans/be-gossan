package es.gossan.be.app.mk.business;

import es.gossan.be.app.mk.mapper.GRPServicioConceptoMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.mk.comercial.GRPServicioConceptoDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IGRPServicioConceptoBusiness extends IBasicBusiness<GRPServicioConceptoDTO, GRPServicioConceptoMapper> {

    GRPServicioConceptoDTO obtenerIntervalo(GRPServicioConceptoDTO dto) throws BusinessException;
}