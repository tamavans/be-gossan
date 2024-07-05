package es.gossan.be.app.mk.business;

import java.util.List;

import es.gossan.be.app.mk.mapper.PaquetesMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.common.dto.app.mk.comercial.PaquetesMKDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPaquetesMKBusiness extends IBasicBusiness<PaquetesMKDTO, PaquetesMKMapper> {

    List<PaquetesMKDTO> obtenerPaquetes4Agrupacion(PaquetesMKDTO dto) throws ApiException, BusinessException;
}