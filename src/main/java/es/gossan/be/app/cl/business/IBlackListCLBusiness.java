package es.gossan.be.app.cl.business;

import java.util.List;

import es.gossan.be.app.cl.mapper.BlackListCLMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.callcenter.BlackListCLDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IBlackListCLBusiness extends IBasicBusiness<BlackListCLDTO, BlackListCLMapper> {

    List<BlackListCLDTO> findOR(BlackListCLDTO dto) throws BusinessException;
}