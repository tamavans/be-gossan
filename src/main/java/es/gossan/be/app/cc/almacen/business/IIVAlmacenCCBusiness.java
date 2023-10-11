package es.gossan.be.app.cc.almacen.business;

import java.util.List;

import es.gossan.be.app.cc.almacen.mapper.IVAlmacenCCMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio IVAlmacen.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface IIVAlmacenCCBusiness extends IBasicBusiness<IVAlmacenCCDTO, IVAlmacenCCMapper> {
    List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(IVAlmacenCCDTO criteria) throws BusinessException, ApiException;
}
