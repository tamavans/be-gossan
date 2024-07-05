package es.gossan.be.app.cc.abonados.business;

import es.gossan.be.app.cc.abonados.mapper.PenalizacionCCMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.abonados.PenalizacionCCDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IPenalizacionCCBusiness extends IBasicBusiness<PenalizacionCCDTO, PenalizacionCCMapper> {

    boolean enUso(PenalizacionCCDTO dto) throws BusinessException;

}