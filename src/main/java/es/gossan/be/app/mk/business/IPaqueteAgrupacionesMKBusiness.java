package es.gossan.be.app.mk.business;

import es.gossan.be.app.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.mk.comercial.PaqueteAgrupacionesMKDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPaqueteAgrupacionesMKBusiness extends IBasicBusiness<PaqueteAgrupacionesMKDTO, PaqueteAgrupacionesMKMapper> {

    void borrarPorPaquete(PaqueteAgrupacionesMKDTO dto) throws BusinessException;
}