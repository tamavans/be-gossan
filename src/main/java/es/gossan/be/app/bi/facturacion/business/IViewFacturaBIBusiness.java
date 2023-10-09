package es.gossan.be.app.bi.facturacion.business;

import java.util.List;

import es.gossan.be.app.bi.facturacion.mapper.ViewFacturaBIMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ViewFacturaBIDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IViewFacturaBIBusiness extends IBasicBusiness<ViewFacturaBIDTO, ViewFacturaBIMapper> {

    List<ViewFacturaBIDTO> findFacturasByCliente(ViewFacturaBIDTO dto) throws BusinessException, RuleException, ApiException;

}
