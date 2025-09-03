package es.gossan.be.app.cc.controllers;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.almacen.IVOrdenesCCDTO;
import es.gossan.common.dto.app.cc.almacen.TipoOrdenesEnum;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IVOrdenesCCBusiness;
import es.gossan.kernel.app.cc.almacen.business.IVOrdenesCCBusiness.ClassErrorEnum;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenesCCMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.error.management.ClassIdEnum;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVORDENES)
public class ControllerCCIVOrdenes extends BasicController<IVOrdenesCCDTO, IVOrdenesCCMapper, IVOrdenesCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVOrdenes.class);

    @Override
    @Autowired
    public void setBusiness(IVOrdenesCCBusiness ivOrdenesCCBusiness) {
        super.setBusiness(ivOrdenesCCBusiness);
    }

    @Override
    protected IVOrdenesCCDTO getObjectFor(Long id) {
        return new IVOrdenesCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    // obtenerPorID

    // search

    @ApiIgnore
    @Override
    public IVOrdenesCCDTO create(IVOrdenesCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVOrdenesCCDTO update(IVOrdenesCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVOrdenesCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @ApiOperation(value = "Crea una orden de almacén a almacén")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/createAlmacenAlmacen")
    public IVOrdenesCCDTO createAlmacenAlmacen(@RequestBody IVOrdenesCCDTO dto) {
        dto.setIndOrden(TipoOrdenesEnum.ALMACEN_ALMACEN.getValue());
        try {
            return getBusiness().create(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @ApiOperation(value = "Crea una orden de proveedor a almacén")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/createProveedorAlmacen")
    public IVOrdenesCCDTO createProveedorAlmacen(@RequestBody IVOrdenesCCDTO dto) {
        dto.setIndOrden(TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue());
        try {
            return getBusiness().create(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
    @PutMapping(path = "/updateProveedorAlmacen")
    public IVOrdenesCCDTO updateProveedorAlmacen(@RequestBody IVOrdenesCCDTO dto) {
        try {
            if (dto.getIndOrden().intValue() != TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue())
                throw new ApiException(ClassIdEnum.CLASS_IV_ORDENES_CC_BUSINESS, ClassErrorEnum.ERROR_1003);

            return getBusiness().modify(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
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
            @ApiParam(value = "Identificador de la entidad a modificar", example = "1") @PathVariable Long id, //
            @ApiParam(value = "JSON con los miembros a modificar", name = "body") @RequestBody JsonMergePatch jsonMerge) {
        try {
            IVOrdenesCCDTO dto = getBusiness().findById(new IVOrdenesCCDTO(id));

            if (dto.getIndOrden().intValue() != TipoOrdenesEnum.PROVEEDOR_ALMACEN.getValue())
                throw new ApiException(ClassIdEnum.CLASS_IV_ORDENES_CC_BUSINESS, ClassErrorEnum.ERROR_1003);

            dto = mergePatch(jsonMerge, dto, IVOrdenesCCDTO.class);
            return getBusiness().modify(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
