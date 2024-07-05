package es.gossan.be.app.mk.business;

import java.util.List;

import es.gossan.be.app.mk.mapper.ServiciosMKMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.mk.comercial.ServiciosMKDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IServiciosMKBusiness extends IBasicBusiness<ServiciosMKDTO, ServiciosMKMapper> {

    void modifyAll(List<ServiciosMKDTO> servicios) throws RuleException, BusinessException, ApiException;

    List<String> obtenerPaquetes(ServiciosMKDTO dto) throws BusinessException, ApiException;

    List<ServiciosMKDTO> obtenerServiciosVigentes(ServiciosMKDTO dto) throws BusinessException, ApiException;

    List<ServiciosMKDTO> obtenerServiciosSinAsignar() throws BusinessException;
}