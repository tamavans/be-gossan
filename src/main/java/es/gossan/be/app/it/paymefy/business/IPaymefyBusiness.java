package es.gossan.be.app.it.paymefy.business;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.it.ErrorDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceRequestDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceUpdateRequestDTO;

/**
 * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
 */
@Deprecated
public interface IPaymefyBusiness {
    public ErrorDTO invoiceUpdate(InvoiceUpdateRequestDTO dto) throws BusinessException, RuleException;

    public ErrorDTO invoice(InvoiceRequestDTO dto) throws BusinessException, RuleException;
}
