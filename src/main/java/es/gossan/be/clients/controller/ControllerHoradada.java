package es.gossan.be.clients.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.clients.avatel.IHoradadaBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.clients.horadada.ContratarInternetPorDiaDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.GOSCLI.CONTROLLER_HORADADA)
public class ControllerHoradada {

    private static final Logger logger = LoggerFactory.getLogger(ControllerHoradada.class);

    @Autowired
    private IHoradadaBusiness horadadaBusiness;

    @PostMapping(path = "/contratar-internet-por-dia")
    public void contratarInternetPorDia(@RequestBody ContratarInternetPorDiaDTO dto) {
        printLog(dto);
        try {
            horadadaBusiness.contratarInternetPorDia(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/activar-internet-por-dia")
    public void activarInternetPorDia() {
        try {
            horadadaBusiness.activarInternetPorDia();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    private void printLog(ContratarInternetPorDiaDTO dto) {
        try {
            ObjectMapper o = new ObjectMapper();
            logger.info(o.writeValueAsString(dto));
        } catch (Exception e) {
            logger.info("Concepto: " + String.valueOf(dto.getConcepto()));
            logger.info("Direccion: " + String.valueOf(dto.getDireccion()));
            logger.info("Nif: " + String.valueOf(dto.getNif()));
            logger.info("Nombre: " + String.valueOf(dto.getNombre()));
            logger.info("Telefono: " + String.valueOf(dto.getTelefono()));
            logger.info("Email: " + String.valueOf(dto.getEmail()));
            logger.info("CodCliente: " + String.valueOf(dto.getCodCliente()));
            logger.info("Importe: " + String.valueOf(dto.getImporte()));
            logger.info("FecDesde: " + String.valueOf(dto.getFecDesde()));
            logger.info("FecHasta: " + String.valueOf(dto.getFecHasta()));
            logger.info("Dias: " + String.valueOf(dto.getDias()));
        }
    }

}