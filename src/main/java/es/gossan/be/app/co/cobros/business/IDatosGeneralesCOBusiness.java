package es.gossan.be.app.co.cobros.business;

import es.gossan.be.app.co.cobros.mapper.DatosGeneralesCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.co.cobros.DatosGeneralesCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDatosGeneralesCOBusiness extends IBasicBusiness<DatosGeneralesCODTO, DatosGeneralesCOMapper> {

    DatosGeneralesCODTO obtenerDatos() throws BusinessException, ApiException;
}