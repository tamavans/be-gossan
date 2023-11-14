package es.gossan.be.app.cc.controllers;

import java.util.List;

import javax.json.JsonMergePatch;
import javax.json.JsonValue;

import org.apache.http.HttpStatus;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.app.cc.almacen.business.IVOrdenesCCBusiness;
import es.gossan.be.app.cc.almacen.business.IVOrdenesCCBusiness.ClassErrorEnum;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@Scope("prototype")
@RequestMapping("/app/cc/iv-orden")
public class ControllerCCIVOrdenes {

    private static Logger logger = Logger.getLogger(ControllerCCIVOrdenes.class);

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IVOrdenesCCBusiness ivOrdenesCCBusiness;

    @ApiOperation(value = "Devuelve un listado con todas las órdenes")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<IVOrdenesCCDTO> obtenerTodos() {

        List<IVOrdenesCCDTO> list = null;
        try {
            list = ivOrdenesCCBusiness.findAll(null);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

    @ApiOperation(value = "Devuelve la orden correspondiente al ID indicado")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public IVOrdenesCCDTO obtenerPorID(@PathVariable Long id) {
        try {
            return ivOrdenesCCBusiness.findById(new IVOrdenesCCDTO(id));
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Devuelve un listado de órdenes según un criterio de búsqueda")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<IVOrdenesCCDTO> search(@RequestBody IVOrdenesCCDTO dto) {
        try {
            return ivOrdenesCCBusiness.find(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Elimina la orden correspondiente al ID indicado")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        try {
            ivOrdenesCCBusiness.delete(new IVOrdenesCCDTO(id));
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Crea una orden de almacén a almacén")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/createAlmacenAlmacen", method = RequestMethod.POST)
    public IVOrdenesCCDTO createAlmacenAlmacen(@RequestBody IVOrdenesCCDTO dto) {
        dto.setIndOrden(TipoOrdenesEnum.ALMACEN_ALMACEN.getValue());
        try {
            return ivOrdenesCCBusiness.create(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Crea una orden de proveedor a almacén")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/createProveedorAlmacen", method = RequestMethod.POST)
    public IVOrdenesCCDTO createProveedorAlmacen(@RequestBody IVOrdenesCCDTO dto) {
        dto.setIndOrden(TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue());
        try {
            return ivOrdenesCCBusiness.create(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Actualiza una orden de proveedor a almacén", notes = "Actualizará la entidad completa, por lo que requiere de todos los campos obligatorios")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/updateProveedorAlmacen", method = RequestMethod.PUT)
    public IVOrdenesCCDTO updateProveedorAlmacen(@RequestBody IVOrdenesCCDTO dto) {

        try {
            if (dto.getIndOrden().intValue() != TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue())
                throw new ApiException(ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0003.getDescription()),
                        String.format("%s%s", ClassIdEnum.CLASS_0002.getCode(), ClassErrorEnum.ERROR_0003.getCode()));

            return ivOrdenesCCBusiness.modify(dto);
        } catch (RuleException re) {
            logger.warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Aplica modificaciones parciales a la orden correspondiente al ID indicado", notes = "En las modificaciones de miembros se tendrá en cuenta las siguientes consideraciones:<br />- Si la entidad contiene el miembro, el valor se reemplaza<br />- Los valores nulos indican que los valores existentes en la entidad deben eliminarse<br />- El valor de los miembros no informados de la entidad no se modificarán")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PatchMapping(path = "updateProveedorAlmacen/{id}", consumes = "application/merge-patch+json")
    public IVOrdenesCCDTO updatePatchProveedorAlmacen(//
            @ApiParam(value = "Identificador de la entidad a modificar") @PathVariable Long id, //
            @ApiParam(value = "JSON con los miembros a modificar", name = "body") @RequestBody JsonMergePatch jsonMerge) {
        try {
            IVOrdenesCCDTO dto = ivOrdenesCCBusiness.findById(new IVOrdenesCCDTO(id));

            if (dto.getIndOrden().intValue() != TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue())
                throw new ApiException(ErrorManagement.exceptionMessage(ClassErrorEnum.ERROR_0003.getDescription()),
                        String.format("%s%s", ClassIdEnum.CLASS_0002.getCode(), ClassErrorEnum.ERROR_0003.getCode()));

            dto = mergePatch(jsonMerge, dto);
            return ivOrdenesCCBusiness.modify(dto);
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

    private IVOrdenesCCDTO mergePatch(JsonMergePatch mergePatch, IVOrdenesCCDTO dto) {

        JsonValue target = objectMapper.convertValue(dto, JsonValue.class);

        JsonValue patched = mergePatch.apply(target);

        return objectMapper.convertValue(patched, IVOrdenesCCDTO.class);
    }
}
