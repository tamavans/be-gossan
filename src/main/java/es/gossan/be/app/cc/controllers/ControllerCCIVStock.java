package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.http.HttpStatus;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.almacen.business.IIVStocksCCBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-stock")
public class ControllerCCIVStock {
    private static Logger logger = Logger.getLogger(ControllerCCIVStock.class);

    @Autowired
    private IIVStocksCCBusiness ivStocksCCBusiness;

    @ApiOperation(value = "Devuelve un listado con todas las entidades")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<IVStocksCCDTO> obtenerTodos() {

        List<IVStocksCCDTO> list = null;
        try {
            list = ivStocksCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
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
    @RequestMapping(path = "/{almacen}/{articulo}", method = RequestMethod.GET)
    public IVStocksCCDTO obtenerById(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return ivStocksCCBusiness.findById(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Devuelve un listado de entidades según un criterio de búsqueda")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<IVStocksCCDTO> search(@RequestBody IVStocksCCDTO dto) {
        try {
            return ivStocksCCBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Elimina la entidad correspondiente al ID indicado")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/{almacen}/{articulo}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long articulo, @PathVariable Long almacen) {
        try {
            ivStocksCCBusiness.delete(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/calcularTotal/{almacen}/{articulo}", method = RequestMethod.GET)
    public Double calcularTotal(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return ivStocksCCBusiness.calcularTotal(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    /**
     * Devuelve el número total de equipos asignados.
     * 
     * @param dto
     * @return
     */
    @RequestMapping(path = "/calcularAsignados/{almacen}/{articulo}", method = RequestMethod.GET)
    public Double calcularAsignados(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return ivStocksCCBusiness.calcularAsignados(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    /**
     * Devuelve el número total de equipos libres.
     * 
     * @param dto
     * @return
     */
    @RequestMapping(path = "/calcularLibres/{almacen}/{articulo}", method = RequestMethod.GET)
    public Integer calcularLibres(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return ivStocksCCBusiness.calcularLibres(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    /**
     * Devuelve el número total de equipos sin referencia.
     * 
     * @param dto
     * @return
     */
    @RequestMapping(path = "/calcularSinReferencia/{almacen}/{articulo}", method = RequestMethod.GET)
    public Integer calcularSinReferencia(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return ivStocksCCBusiness.calcularSinReferencia(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
