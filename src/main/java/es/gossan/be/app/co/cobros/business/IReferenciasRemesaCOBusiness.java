package es.gossan.be.app.co.cobros.business;

import es.gossan.be.app.co.cobros.mapper.ReferenciasRemesaCOMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.ReferenciasRemesaCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IReferenciasRemesaCOBusiness extends IBasicBusiness<ReferenciasRemesaCODTO, ReferenciasRemesaCOMapper> {

    void actualizarCuenta(ReferenciasRemesaCODTO dto) throws BusinessException;

    String generaRefRemesa(ReferenciasRemesaCODTO dto);

    int tipoCliente(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException;

    void eliminarMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException;

    void establecerMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException, ApiException;

    void actualizaMandato(ReferenciasRemesaCODTO dto) throws RuleException, BusinessException, ApiException;
}