package es.gossan.be.system.param.business;

import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.system.param.mapper.ParamGSMapper;
import es.gossan.common.dto.app.gs.param.FinalParamGSEnum;
import es.gossan.common.dto.app.gs.param.ParamGSDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IParamGSBusiness extends IBasicBusiness<ParamGSDTO, ParamGSMapper> {

    ParamGSDTO obtenerParametro(FinalParamGSEnum param) throws BusinessException;

    String obtenerValor(FinalParamGSEnum parametro) throws BusinessException;

    String obtenerValor(String parametro) throws BusinessException;

    ParamGSDTO obtenerParametro(String param) throws BusinessException;

    String obtenerValor(FinalParamGSEnum parametro, String defecto) throws BusinessException;

    String obtenerValor(String parametro, String defecto) throws BusinessException;
}