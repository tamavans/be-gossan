package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.co.cobros.business.ICarteraCOBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.kernel.error.management.GenericErrorEnum;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.co.cobros.CambiarSistemaPagoDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CARTERA)
public class ControllerCOCartera {

    private static Logger logger = LoggerFactory.getLogger(ControllerCOCartera.class);

    @Autowired
    ICarteraCOBusiness carteraCOBusiness;

    @ApiOperation(value = "Devuelve un listado con todas las entidades")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/")
    public List<CarteraCODTO> obtenerTodos() {

        List<CarteraCODTO> list = null;
        try {
            list = carteraCOBusiness.findAll(null);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
        return list;
    }

    @ApiOperation(value = "Devuelve una entidad correspondiente al ID indicado")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/{id}")
    public CarteraCODTO obtenerPorID(@PathVariable Long id) {

        try {
            return carteraCOBusiness.findById(new CarteraCODTO().setIdObject(id));
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Devuelve un listado de entidades según un criterio de búsqueda")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/search")
    public List<CarteraCODTO> search(@RequestBody CarteraCODTO dto) {
        try {
            return carteraCOBusiness.find(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/deudaTotalCliente/{codCliente}")
    public Double deudaTotalCliente(@PathVariable long codCliente) {
        try {
            return carteraCOBusiness.deudaTotalCliente(new CarteraCODTO().setCodClienteObject(codCliente));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerImporteClienteCartera/{codCliente}")
    public Double obtenerImporteClienteCartera(@PathVariable long codCliente) {
        try {
            return carteraCOBusiness.obtenerImporteClienteCartera(new CarteraCODTO().setCodClienteObject(codCliente));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/existeEnCarteraPorNumFactInterno/{numFactInterno}")
    public Long existeEnCarteraPorNumFactInterno(@PathVariable long numFactInterno) {
        try {
            return carteraCOBusiness.existeEnCarteraPorNumFactInterno(new CarteraCODTO(new FacturaBIDTO(numFactInterno)));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/findCSBExtraordinario")
    public List<CarteraCODTO> findCSBExtraordinario(@RequestBody CarteraCODTO dto) {
        try {
            return carteraCOBusiness.findCSBExtraordinario(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerDatosPago/{numfactura}")
    public List<CarteraCODTO> obtenerDatosPago(@PathVariable long numfactura) {
        try {
            return carteraCOBusiness.obtenerDatosPago(new CarteraCODTO(new FacturaBIDTO(numfactura)));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/updateCSBExtra")
    public void updateCSBExtra(@RequestBody List<CarteraCODTO> dtos) {
        try {
            carteraCOBusiness.updateCSBExtra(dtos);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PutMapping(path = "/cambiarSistemaPago")
    public void cambiarSistemaPago(@RequestBody CambiarSistemaPagoDTO dto) {
        try {
            validate(dto);

            if (dto.getCartera() != null && !dto.getCartera().isEmpty()) {
                for (CarteraCODTO item : dto.getCartera()) {
                    item.setIndFormapago(dto.getIndFormaPago());
                    item.setTxtNumformatopago(dto.getTxtNumFormatoPago());
                    item.setCodCliente(dto.getCodCliente());
                    item.setTxtTitular(dto.getTitular());

                    carteraCOBusiness.cambiarSistemaPago(item);
                }
            }
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    private void validate(CambiarSistemaPagoDTO dto) throws ApiException {
        if (dto == null) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0001);
        }
        if (dto.getIndFormaPago() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, "indFormaPago");
        }
        if (dto.getCodCliente() == null) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, "codCliente");
        }
        if (StringUtils.isBlank(dto.getTitular())) {
            throw new ApiException(ClassIdEnum.CLASS_0016, GenericErrorEnum.ERROR_0002, "titular");
        }
    }
}
