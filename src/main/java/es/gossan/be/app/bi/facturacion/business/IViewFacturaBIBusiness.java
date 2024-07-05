package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import es.gossan.be.app.bi.facturacion.mapper.ViewFacturaBIMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IViewFacturaBIBusiness extends IBasicBusiness<ViewFacturaBIDTO, ViewFacturaBIMapper> {

    List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

}
