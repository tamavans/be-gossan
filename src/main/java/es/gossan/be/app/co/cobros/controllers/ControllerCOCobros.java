package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.CobrosCOBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.CobroCODTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_COBROS)
public class ControllerCOCobros {

    private static final Logger logger = Logger.getLogger(ControllerCOCobros.class);

    @Autowired
    CobrosCOBusiness cobrosCOBusiness;

    @ApiOperation(value = "Cargo en tarjeta", notes = "Envía un cargo a la tarjeta del cliente de las deudas del cliente venciadas a día en el que se ejecuta el procedimiento.")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "codFormaPago", type = "Long", required = false, value = "Identificador de la forma de pago cuyas deudas serán cargadas en la tarjeta de los clientes."),
            @ApiImplicitParam(name = "emails", type = "String", required = false, value = "Direcciones de correo electrónico separadas por coma (,) o punto y coma (;) a las que se notificara una vez finalizado el proceso.") })
    @RequestMapping(path = "/cargos-en-tarjeta", method = RequestMethod.POST)
    public void cargosEnTarjeta(@RequestBody CobroCODTO cobro) {
        try {
            cobrosCOBusiness.chargesCreditCard(cobro);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
