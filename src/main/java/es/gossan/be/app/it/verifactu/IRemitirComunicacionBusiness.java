package es.gossan.be.app.it.verifactu;

import java.util.List;

import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.it.aeat.verifactu.respuestasuministro.RespuestaExpedidaType;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

public interface IRemitirComunicacionBusiness {

    @Data
    @SuperBuilder
    @EqualsAndHashCode
    @ToString
    @NoArgsConstructor
    public class Response {
        private ComunicacionVFDTO comunicacion;
        private List<RespuestaExpedidaType> respuestaLinea;
    }

    public Response doAction(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException, ServiceException;

}
