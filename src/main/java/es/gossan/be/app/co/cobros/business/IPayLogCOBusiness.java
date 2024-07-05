package es.gossan.be.app.co.cobros.business;

import es.gossan.be.app.co.cobros.mapper.PayLogCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.co.cobros.PayLogCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPayLogCOBusiness extends IBasicBusiness<PayLogCODTO, PayLogCOMapper> {

    Long estado(PayLogCODTO dto) throws BusinessException;

    String newOrder() throws BusinessException;

    PayLogCODTO getByOrder(PayLogCODTO dto) throws BusinessException;

}