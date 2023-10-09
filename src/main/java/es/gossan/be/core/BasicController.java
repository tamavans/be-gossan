package es.gossan.be.core;

import java.lang.reflect.ParameterizedType;
import java.util.List;

import javax.json.JsonMergePatch;
import javax.json.JsonValue;

import org.apache.http.HttpStatus;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.core.BasicDTO;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

public abstract class BasicController<DTO extends BasicDTO, DAO extends BaseMapperInterface<DTO>, BUSINESS extends IBasicBusiness<DTO, DAO>> {

    private BUSINESS business;
    @Autowired
    private ObjectMapper objectMapper;

    @ApiOperation(value = "Devuelve un listado con todas las entidades")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<DTO> obtenerTodos() {

        List<DTO> list = null;
        try {
            list = business.findAll(null);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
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
    @RequestMapping(path = "/{id}", method = RequestMethod.GET)
    public DTO obtenerPorID(@PathVariable Long id) {
        try {
            return business.findById(getObjectFor(id));
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException be) {
            getLogger().error(be.getMessage(), be);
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
    public List<DTO> search(@RequestBody DTO dto) {
        try {
            return business.find(dto);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException be) {
            getLogger().error(be.getMessage(), be);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Crea una nueva entidad")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/", method = RequestMethod.POST)
    public DTO create(@RequestBody DTO newParam) {
        try {
            return business.create(newParam);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @ApiOperation(value = "Actualiza una entidad", notes = "Actualizará la entidad completa, por lo que requiere de todos los campos obligatorios")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @RequestMapping(path = "/", method = RequestMethod.PUT)
    public DTO update(@RequestBody DTO modifyParam) {

        try {
            return business.modify(modifyParam);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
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
    @RequestMapping(path = "/{id}", method = RequestMethod.DELETE)
    public void delete(@PathVariable Long id) {
        try {
            business.delete(getObjectFor(id));
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    protected void setBusiness(BUSINESS business) {
        this.business = business;
    }

    protected BUSINESS getBusiness() {
        return this.business;
    }

    protected abstract DTO getObjectFor(Long id);

    protected abstract Logger getLogger();

    @ApiOperation(value = "Aplica modificaciones parciales a la entidad correspondiente al ID indicado", notes = "En las modificaciones de miembros se tendrá en cuenta las siguientes consideraciones:<br />- Si la entiedad contiene el miembro, el valor se reemplaza<br />- Los valores nulos indican que los valores existentes en la entidad deben eliminarse<br />- El valor de los miembros no informados de la entidad no se modificarán")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public DTO updatePatch(//
            @ApiParam(value = "Identificador de la entidad a modificar") @PathVariable Long id, //
            @ApiParam(value = "JSON con los miembros a modificar", name = "body") @RequestBody JsonMergePatch jsonMerge) {
        try {
            DTO dto = business.findById(getObjectFor(id));

            @SuppressWarnings("unchecked")
            Class<DTO> persistentClass = (Class<DTO>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];

            dto = mergePatch(jsonMerge, dto, persistentClass);

            return business.modify(dto);
        } catch (RuleException re) {
            getLogger().warn(re.getMessage(), re);
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    private DTO mergePatch(JsonMergePatch mergePatch, DTO dto, Class<DTO> persistentClass) {

        // Convert the Java bean to a JSON document
        JsonValue target = objectMapper.convertValue(dto, JsonValue.class);

        // Apply the JSON Merge Patch to the JSON document
        JsonValue patched = mergePatch.apply(target);

        // Convert the JSON document to a Java bean and return it
        return objectMapper.convertValue(patched, persistentClass);
    }
}
