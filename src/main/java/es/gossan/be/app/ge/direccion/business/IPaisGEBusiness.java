package es.gossan.be.app.ge.direccion.business;

import java.util.List;

import es.gossan.be.app.ge.direccion.mapper.PaisGEMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.ge.direccion.PaisGEDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IPaisGEBusiness extends IBasicBusiness<PaisGEDTO, PaisGEMapper> {

    List<PaisGEDTO> obtenerPaisDefault() throws BusinessException;

}
