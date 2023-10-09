package es.gossan.be.clients.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.clients.avatel.IHoradadaBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.clients.horadada.ContratarInternetPorDiaDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/clients/horadada")
public class ControllerHoradada {

    private static final Logger logger = Logger.getLogger(ControllerHoradada.class);

    @Autowired
    private IHoradadaBusiness horadadaBusiness;

    @RequestMapping(path = "/contratar-internet-por-dia", method = RequestMethod.POST)
    public void contratarInternetPorDia(@RequestBody ContratarInternetPorDiaDTO dto) {
        printLog(dto);
        try {
            horadadaBusiness.contratarInternetPorDia(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/activar-internet-por-dia", method = RequestMethod.POST)
    public void activarInternetPorDia() {
        try {
            horadadaBusiness.activarInternetPorDia();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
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