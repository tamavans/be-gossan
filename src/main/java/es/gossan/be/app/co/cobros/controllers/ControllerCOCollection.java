package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.ICollectionCOBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.CollectionsCODTO;
import es.gossan.common.lang.FinalKeyPropertiesEnum;
import es.gossan.common.utils.IUtilsMessages;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/collection")
public class ControllerCOCollection {

    private static final Logger logger = Logger.getLogger(ControllerCOCollection.class);

    @Autowired
    private ICollectionCOBusiness collectionCOBusiness;

    @Autowired
    private IUtilsMessages utilsMessages;

    @ApiImplicitParams({
            @ApiImplicitParam(name = "codIntroCartera", dataType = "long", value = "Obligatorio. Identifica el movimiento de cartera que desaplica"),
            @ApiImplicitParam(name = "codCliente", dataType = "long", value = "Opcional. Código de cliente, si no se indica se recupera del movimiento que se desaplica."),
            @ApiImplicitParam(name = "fecDesaplicacion", dataType = "long", value = "Opcional. Fecha, si no se indica se informa la fecha actual."),
            @ApiImplicitParam(name = "indDesaplicacion", dataType = "int", value = "Opcional. Tipo de desaplicación"),
            @ApiImplicitParam(name = "txtObservaciones", dataType = "string", value = "Opcional. Observaciones") })
    @RequestMapping(path = "/desaplicar-pago", method = RequestMethod.POST)
    public Integer bfnDesAplicarPago(@RequestBody CollectionsCODTO dto) {
        try {
            if (dto.getCodIntroCartera() == null) {
                throw new UnprocessableEntity(utilsMessages.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "codIntroCartera"));
            }
            return collectionCOBusiness.bfnDesAplicarPago(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiImplicitParams({ @ApiImplicitParam(name = "deuda", value = "Obligatorio. Listado de deuda en cartera a refinanciar"),
            @ApiImplicitParam(name = "deuda.id", dataType = "long", value = "Obligatorio. Identifica una deuda en cartera."),
            @ApiImplicitParam(name = "codCliente", dataType = "long", value = "Obligatorio. Código de cliente."),
            @ApiImplicitParam(name = "numMeses", dataType = "int", value = "Obligatorio. Número de meses a refinanciar."),
            @ApiImplicitParam(name = "codFormaPago", dataType = "long", value = "Obligatorio. Indentifica la forma de pago"),
            @ApiImplicitParam(name = "txtFormaPago", dataType = "string", value = "Obligatorio. NCCC"),
            @ApiImplicitParam(name = "fecIni", dataType = "long", value = "Fecha de incio de la refinanciación") })
    @RequestMapping(path = "/refinanciar-deuda", method = RequestMethod.POST)
    public Double refinanciarDeuda(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.refinanciarDeuda(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiImplicitParams({
            @ApiImplicitParam(name = "codIntroCartera", dataType = "long", value = "Obligatorio. Identifica el movimiento de cartera a pagar."),
            @ApiImplicitParam(name = "importe", dataType = "double", value = "Obligatorio. Cantidad a pagar parcial o total."),
            @ApiImplicitParam(name = "codCliente", dataType = "long", value = "Obligatorio. Código de cliente."),
            @ApiImplicitParam(name = "numfactinterno", dataType = "long", value = "Opcional. Indentificador de facura."),
            @ApiImplicitParam(name = "realizaPago", dataType = "int", value = "Obligatorio. 3 Pago Manual y Amortizar, 2 Ajuste interno"),
            @ApiImplicitParam(name = "codTipodocum", dataType = "int", value = "Opcional. Se utiliza para indicar que es un abono."),
            @ApiImplicitParam(name = "codProceso", dataType = "int", value = "Obligatorio indica el tipo de pago: Pago Manual, Ajuste interno, ..."),
            @ApiImplicitParam(name = "txtObservaciones", dataType = "long", value = "Opcional. Observaciones"),
            @ApiImplicitParam(name = "fecCargo", dataType = "long", value = "Fecha de operación"),
            @ApiImplicitParam(name = "codRemesa", dataType = "long", value = "Opcional. Indicador de Remesa ") })
    @RequestMapping(path = "/pagar-deuda", method = RequestMethod.POST)
    public Integer vfnPagos(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.vfnPagos(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiImplicitParams({ @ApiImplicitParam(name = "importe", dataType = "double", value = "Obligatorio. Cantidad a pagar parcial o total."),
            @ApiImplicitParam(name = "codCliente", dataType = "long", value = "Obligatorio. Código de cliente."),
            @ApiImplicitParam(name = "txtObservaciones", dataType = "long", value = "Obligatorio. Observaciones"),
            @ApiImplicitParam(name = "codFormaPago", dataType = "long", value = "Obligatorio. Indentifica la forma de pago"),
            @ApiImplicitParam(name = "txtFormaPago", dataType = "string", value = "Obligatorio. NCCC"),
            @ApiImplicitParam(name = "titular", dataType = "string", value = "Obligatorio. Titular de la operación"),
            @ApiImplicitParam(name = "codCabeceraCaja", dataType = "long", value = "Obligatorio. Caja asociada") })
    @RequestMapping(path = "/ingreso-a-cuenta", method = RequestMethod.POST)
    public Long ingresoACuenta(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.ingresoACuenta(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiImplicitParams({
            @ApiImplicitParam(name = "codIntroCartera", dataType = "long", value = "Obligatorio. Identifica el movimiento de cartera a pagar."),
            @ApiImplicitParam(name = "codTipodocum", dataType = "int", value = "Opcional. Se utiliza para indicar que es un abono."),
            @ApiImplicitParam(name = "codCliente", dataType = "long", value = "Obligatorio. Código de cliente."),
            @ApiImplicitParam(name = "txtObservaciones", dataType = "long", value = "Obligatorio. Observaciones"),
            @ApiImplicitParam(name = "numFact", dataType = "string", value = "Opcinal. Número de factura") })
    @RequestMapping(path = "/amortizar", method = RequestMethod.POST)
    public Double amortizar(@RequestBody CollectionsCODTO dto) {
        try {
            return collectionCOBusiness.amortizar(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
