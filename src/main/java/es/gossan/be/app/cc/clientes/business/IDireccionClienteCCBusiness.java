package es.gossan.be.app.cc.clientes.business;

import java.util.List;

import es.gossan.be.app.cc.clientes.mapper.DireccionClienteCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.DireccionClienteCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IDireccionClienteCCBusiness extends IBasicBusiness<DireccionClienteCCDTO, DireccionClienteCCMapper> {

    List<Long> existeDireccion(DireccionClienteCCDTO dto) throws BusinessException, RuleException;
}