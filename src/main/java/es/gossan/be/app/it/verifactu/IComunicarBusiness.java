package es.gossan.be.app.it.verifactu;

import java.util.List;

import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.it.aeat.verifactu.respuestasuministro.RespuestaExpedidaType;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IComunicarBusiness {

    public class Response {
        private ComunicacionVFDTO comunicacion;
        private String tiempoEsperaEnvio;
        private List<RespuestaExpedidaType> respuestaLinea;

        public ComunicacionVFDTO getComunicacion() {
            return comunicacion;
        }

        public void setComunicacion(ComunicacionVFDTO comunicacion) {
            this.comunicacion = comunicacion;
        }

        public String getTiempoEsperaEnvio() {
            return tiempoEsperaEnvio;
        }

        public void setTiempoEsperaEnvio(String tiempoEsperaEnvio) {
            this.tiempoEsperaEnvio = tiempoEsperaEnvio;
        }

        public List<RespuestaExpedidaType> getRespuestaLinea() {
            return respuestaLinea;
        }

        public void setRespuestaLinea(List<RespuestaExpedidaType> respuestaLinea) {
            this.respuestaLinea = respuestaLinea;
        }
    }

    public Response doAction(ComunicacionVFDTO comunicacion, boolean test) throws BusinessException, RuleException, ApiException, ServiceException;

}
