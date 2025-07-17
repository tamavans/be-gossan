package es.gossan.be.core;

import java.lang.reflect.ParameterizedType;
import java.util.List;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalServerErrorException;
import es.gossan.common.dto.core.BasicDTO;
import es.gossan.kernel.core.BaseMapperInterface;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.ApiMailException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessMailException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.core.utils.IUtilsMessages;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

public abstract class BasicController<DTO extends BasicDTO, DAO extends BaseMapperInterface<DTO>, BUSINESS extends IBasicBusiness<DTO, DAO>> {

    private BUSINESS business;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @ApiOperation(value = "Devuelve un listado con todas las entidades")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/")
    public List<DTO> obtenerTodos() {
        try {
            return business.findAll(null);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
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
    public DTO obtenerPorID(@PathVariable Long id) {
        try {
            return business.findById(getObjectFor(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
    public List<DTO> search(@RequestBody DTO dto) {
        try {
            return business.find(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @ApiOperation(value = "Crea una nueva entidad")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/")
    public DTO create(@RequestBody DTO newParam) {
        try {
            beforeCreateBusiness(newParam);
            return business.create(newParam);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
    @PutMapping(path = "/")
    public DTO update(@RequestBody DTO modifyParam) {
        try {
            beforeUpdateBusiness(modifyParam);
            return business.modify(modifyParam);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
    @DeleteMapping(path = "/{id}")
    public void delete(@PathVariable Long id) {
        try {
            business.delete(getObjectFor(id));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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

    @ApiOperation(value = "Aplica modificaciones parciales a la entidad correspondiente al ID indicado", notes = "En las modificaciones de miembros se tendrá en cuenta las siguientes consideraciones:<br />- Si la entidad contiene el miembro, el valor se reemplaza<br />- Los valores nulos indican que los valores existentes en la entidad deben eliminarse<br />- El valor de los miembros no informados de la entidad no se modificarán")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public DTO updatePatch(//
            @ApiParam(value = "Identificador de la entidad a modificar", example = "1") @PathVariable Long id, //
            @ApiParam(value = "JSON con los miembros a modificar", name = "body") @RequestBody JsonMergePatch jsonMerge) {
        try {
            DTO dto = business.findById(getObjectFor(id));

            @SuppressWarnings("unchecked")
            Class<DTO> persistentClass = (Class<DTO>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
            beforeUpdateBusiness(dto);
            dto = mergePatch(jsonMerge, dto, persistentClass);

            return business.modify(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    protected void beforeCreateBusiness(DTO dto) throws BusinessException, RuleException, ApiException {

    }

    protected void beforeUpdateBusiness(DTO dto) throws BusinessException, RuleException, ApiException {

    }

    protected DTO mergePatch(JsonMergePatch mergePatch, DTO dto, Class<DTO> persistentClass)
            throws JsonProcessingException, IllegalArgumentException, JsonPatchException {
        JsonNode patched = mergePatch.apply(objectMapper.convertValue(dto, JsonNode.class));

        return objectMapper.treeToValue(patched, persistentClass);
    }

    public static void managerException(Throwable th, Logger logger) {
        managerException(th, logger, null);
    }

    public static void managerException(Throwable th, Logger logger, @Nullable IUtilsMessages utilsMessages)
            throws UnprocessableEntity, InternalServerErrorException {
        if (th instanceof BusinessException be) {
            String message;

            if (utilsMessages == null) {
                message = be.getMessage();
            } else {
                message = be.getMessage(utilsMessages);
            }

            logger.error(message, th);

            throw new InternalServerErrorException();
        } else if (th instanceof RuleException re) {
            String message;

            if (utilsMessages == null) {
                message = re.getMessage();
            } else {
                message = re.getMessage(utilsMessages);
            }

            logger.debug(message, re);

            if (re.getCode() == null) {
                throw new UnprocessableEntity(message, re);
            } else {
                throw new UnprocessableEntity(message, re.getCode(), re.getClass().getSimpleName(), re);
            }
        } else if (th instanceof ApiException ae) {
            String message;

            if (utilsMessages == null) {
                message = ae.getMessage();
            } else {
                message = ae.getMessage(utilsMessages);
            }

            logger.warn(message, ae);

            if (ae.getCode() == null) {
                throw new UnprocessableEntity(message, ae);
            } else {
                throw new UnprocessableEntity(message, ae.getCode(), ae.getClass().getSimpleName(), ae);
            }
        } else if (th instanceof BusinessMailException bme) {
            String message;

            if (utilsMessages == null) {
                message = bme.getMessage();
            } else {
                message = bme.getMessage(utilsMessages);
            }

            logger.error(message, th);

            throw new InternalServerErrorException();
        } else if (th instanceof ApiMailException ame) {
            String message;

            if (utilsMessages == null) {
                message = ame.getMessage();
            } else {
                message = ame.getMessage(utilsMessages);
            }

            logger.warn(message, ame);

            if (ame.getCode() == null) {
                throw new UnprocessableEntity(message, ame);
            } else {
                throw new UnprocessableEntity(message, ame.getCode(), ame.getClass().getSimpleName(), ame);
            }
        } else {
            logger.error(th.getMessage(), th);

            throw new InternalServerErrorException();
        }
    }

    protected void managerException(Throwable th) throws UnprocessableEntity, InternalServerErrorException {
        managerException(th, getLogger(), utilsMessages);
    }
}
