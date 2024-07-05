package es.gossan.be.app.mk.business;

import es.gossan.be.app.mk.mapper.AgrupacionesDescuentosMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.AgrupacionesDescuentosMKDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAgrupacionesDescuentosMKBusiness extends IBasicBusiness<AgrupacionesDescuentosMKDTO, AgrupacionesDescuentosMKMapper> {

    void desvincularCuadrantes(AgrupacionesDescuentosMKDTO dto) throws BusinessException;

    void persistirRelacion(AgrupacionesDescuentosMKDTO dto) throws BusinessException, RuleException, ApiException;
}