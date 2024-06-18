package es.gossan.be.app.it.paymefy.business;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Method;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;

import es.gossan.be.app.it.GosServicesConn;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.it.ErrorDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceRequestDTO;
import es.gossan.common.dto.app.it.paymefy.InvoiceUpdateRequestDTO;
import jakarta.annotation.PostConstruct;

@Component("paymefyClient")
@Scope("prototype")
public class PaymefyClientServer extends GosServicesConn {

    @Override
    @PostConstruct
    public void init() {
        super.init();
    }

    public ErrorDTO invoiceUpdate(InvoiceUpdateRequestDTO dto) throws BusinessException, RuleException {
        ClassicHttpResponse response = null;

        response = sendRequest(Method.POST, "/paymefy/invoice/update", dto);

        return readResponseOtherEntity(response, new TypeReference<ErrorDTO>() {
        });
    }

    public ErrorDTO invoice(InvoiceRequestDTO dto) throws BusinessException, RuleException {
        ClassicHttpResponse response = null;

        response = sendRequest(Method.POST, "/paymefy/invoice", dto);

        return readResponseOtherEntity(response, new TypeReference<ErrorDTO>() {
        });
    }
}
