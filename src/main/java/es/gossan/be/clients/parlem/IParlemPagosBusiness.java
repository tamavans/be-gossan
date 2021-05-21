package es.gossan.be.clients.parlem;

import java.io.Serializable;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.CodigoProcesoPagoEnum;

public interface IParlemPagosBusiness extends Serializable {

    void pagarDeudaFactura(Long id, CodigoProcesoPagoEnum modoPago) throws BusinessException, RuleException;

    void aplicarDevolucionFactura(DevolucionFacturaDTO devolucionFactura) throws BusinessException, RuleException;

    void aplicarCambiosPim(AplicarCambiosPimDTO aplicarCambiosPim) throws BusinessException, RuleException;
}
