package es.gossan.be.app.it.masmovil.business;

import java.util.List;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Method;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;

import es.gossan.be.app.it.GosServicesConn;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.it.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.common.dto.app.it.telefonia.movil.LineaTelefonicaDTO;
import jakarta.annotation.PostConstruct;

@Component("masMovilClient")
@Scope("prototype")
public class MasMovilClientServer extends GosServicesConn {

    @Override
    @PostConstruct
    public void init() {
        super.init();
    }

    public List<ClienteTelfoniaDTO> findCustomer(ClienteCCDTO cliente) throws BusinessException, RuleException {
        ClassicHttpResponse response = null;
        ClienteTelfoniaDTO dto = new ClienteTelfoniaDTO();
        dto.setFiscalId(cliente.getTxtIndfiscal());
        response = sendRequest(Method.POST, "/telefonia/mm/customer/search", dto);

        return readResponseOtherEntity(response, new TypeReference<List<ClienteTelfoniaDTO>>() {
        });

    }

    public List<LineaTelefonicaDTO> findLine(LineaTelefonicaDTO dto) throws BusinessException, RuleException {

        ClassicHttpResponse response = null;
        response = sendRequest(Method.POST, "/telefonia/mm/lineas/movil/search", dto);
        return readResponseOtherEntity(response, new TypeReference<List<LineaTelefonicaDTO>>() {
        });

    }

    public LineaTelefonicaDTO portabilityDetail(String contrato) throws BusinessException, RuleException {
        ClassicHttpResponse response = null;
        response = sendRequest(Method.GET, "/telefonia/mm/lineas/movil/port/detail/" + contrato, null);
        return readResponseOtherEntity(response, new TypeReference<LineaTelefonicaDTO>() {
        });
    }
}
