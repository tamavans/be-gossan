package es.gossan.be.app.cc.atributos.business;

import es.gossan.be.app.cc.atributos.mapper.CATClienteMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.common.dto.app.cc.clientes.CATClienteDTO;

/**
 * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME.
 * 
 * @author jmsanchezmartagon
 * 
 */
public interface ICATClienteBusiness extends IBasicBusiness<CATClienteDTO, CATClienteMapper> {

    CATClienteDTO obtenerCatCliente(CATClienteDTO criteria) throws BusinessException;

    CATClienteDTO obtenerCatClientePorNumFactInterno(Long numFactInterno) throws BusinessException;
}
