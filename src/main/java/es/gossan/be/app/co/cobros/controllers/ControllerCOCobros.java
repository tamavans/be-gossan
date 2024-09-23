package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.CobrosCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.CobroCODTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiOperation;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_COBROS)
public class ControllerCOCobros {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCobros.class);

    @Autowired
    CobrosCOBusiness cobrosCOBusiness;

    @ApiOperation(value = "Cargo en tarjeta", notes = "Envía un cargo a la tarjeta del cliente de las deudas del cliente venciadas a día en el que se ejecuta el procedimiento.")
    @PostMapping(path = "/cargos-en-tarjeta")
    public void cargosEnTarjeta(@RequestBody CobroCODTO cobro) {
        try {
            cobrosCOBusiness.chargesCreditCard(cobro);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
