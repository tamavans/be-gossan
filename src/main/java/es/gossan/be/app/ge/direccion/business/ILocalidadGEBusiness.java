package es.gossan.be.app.ge.direccion.business;

import java.util.List;

import es.gossan.be.app.ge.direccion.mapper.LocalidadGEMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ge.direccion.LocalidadGEDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ILocalidadGEBusiness extends IBasicBusiness<LocalidadGEDTO, LocalidadGEMapper> {

    List<LocalidadGEDTO> obtenerCombo(LocalidadGEDTO dto) throws BusinessException;

}
