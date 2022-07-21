package es.gossan.be.clients.parlem.business;

import java.io.Serializable;

import es.gossan.be.clients.parlem.dto.DevolucionFacturaDTO;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;

public interface IParlemPagosBusiness extends Serializable {

    void pagarDeudaFactura(Long id, CodigoProcesoPagoEnum modoPago) throws BusinessException, RuleException, ApiException;

    void aplicarDevolucionFactura(DevolucionFacturaDTO devolucionFactura) throws BusinessException, RuleException, ApiException;

}
