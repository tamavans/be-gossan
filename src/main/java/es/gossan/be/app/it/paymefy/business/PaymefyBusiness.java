package es.gossan.be.app.it.paymefy.business;

import java.io.Serializable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.it.ErrorDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceRequestDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceUpdateRequestDTO;

/**
 * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
 */
@Deprecated
@Component("paymefyBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaymefyBusiness implements IPaymefyBusiness, Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -6880931243255433312L;
    // private static final Logger logger = Logger.getLogger(PaymefyBusiness.class);

    @Autowired
    private PaymefyClientServer paymefyClientServer;

    public ErrorDTO invoiceUpdate(InvoiceUpdateRequestDTO dto) throws BusinessException, RuleException {
        return paymefyClientServer.invoiceUpdate(dto);
    }

    public ErrorDTO invoice(InvoiceRequestDTO dto) throws BusinessException, RuleException {
        return paymefyClientServer.invoice(dto);
    }
}
