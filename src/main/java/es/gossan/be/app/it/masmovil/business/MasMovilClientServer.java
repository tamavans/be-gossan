package es.gossan.be.app.it.masmovil.business;

import java.util.List;

import javax.annotation.PostConstruct;

import org.apache.http.HttpResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;

import es.gossan.be.app.it.GosServicesConn;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.it.telefonia.movil.ClienteTelfoniaDTO;
import es.gossan.common.dto.app.it.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.common.utils.HTTPUtils.METHOD;

@Component("masMovilClient")
@Scope("prototype")
public class MasMovilClientServer extends GosServicesConn {

    @PostConstruct
    public void init() {
        super.init();
    }

    public List<ClienteTelfoniaDTO> findCustomer(ClienteCCDTO cliente) throws BusinessException, RuleException {
        HttpResponse response = null;
        ClienteTelfoniaDTO dto = new ClienteTelfoniaDTO();
        dto.setFiscalId(cliente.getTxtIndfiscal());
        response = sendRequest(METHOD.POST, "/telefonia/mm/customer/search", dto);

        return readResponseOtherEntity(response, new TypeReference<List<ClienteTelfoniaDTO>>() {
        });

    }

    public List<LineaTelefonicaDTO> findLine(LineaTelefonicaDTO dto) throws BusinessException, RuleException {

        HttpResponse response = null;
        response = sendRequest(METHOD.POST, "/telefonia/mm/lineas/movil/search", dto);
        return readResponseOtherEntity(response, new TypeReference<List<LineaTelefonicaDTO>>() {
        });

    }

    public LineaTelefonicaDTO portabilityDetail(String contrato) throws BusinessException, RuleException {
        HttpResponse response = null;
        response = sendRequest(METHOD.GET, "/telefonia/mm/lineas/movil/port/detail/" + contrato, null);
        return readResponseOtherEntity(response, new TypeReference<LineaTelefonicaDTO>() {
        });
    }
}
