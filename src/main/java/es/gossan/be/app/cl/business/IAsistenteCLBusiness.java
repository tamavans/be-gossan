package es.gossan.be.app.cl.business;

import es.gossan.be.app.cl.mapper.AsistenteCLMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.callcenter.AsistenteCLDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IAsistenteCLBusiness extends IBasicBusiness<AsistenteCLDTO, AsistenteCLMapper> {

    void actualizarPantallaInicio(AsistenteCLDTO dto) throws BusinessException;
}