package es.gossan.be.app.cc.controllers;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVArticulosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVStocksCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksCCMapper;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVSTOCK)
public class ControllerCCIVStock extends BasicController<IVStocksCCDTO, IVStocksCCMapper, IIVStocksCCBusiness> {
    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVStock.class);

    @Override
    @Autowired
    public void setBusiness(IIVStocksCCBusiness ivStocksCCBusiness) {
        super.setBusiness(ivStocksCCBusiness);
    }

    @Override
    protected IVStocksCCDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    // obtenerTodos

    @ApiIgnore
    @Override
    public IVStocksCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVStocksCCDTO create(IVStocksCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public IVStocksCCDTO update(IVStocksCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVStocksCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @ApiOperation(value = "Devuelve una entidad correspondiente al ID indicado")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/{almacen}/{articulo}")
    public IVStocksCCDTO obtenerByAlmacenArticulo(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return getBusiness().findById(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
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
    @DeleteMapping(path = "/{almacen}/{articulo}")
    public void deleteAlmacenArticulo(@PathVariable Long articulo, @PathVariable Long almacen) {
        try {
            getBusiness().delete(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/calcularTotal/{almacen}/{articulo}")
    public Double calcularTotal(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return getBusiness().calcularTotal(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Devuelve el número total de equipos asignados.
     */
    @GetMapping(path = "/calcularAsignados/{almacen}/{articulo}")
    public Double calcularAsignados(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return getBusiness().calcularAsignados(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Devuelve el número total de equipos libres.
     */
    @GetMapping(path = "/calcularLibres/{almacen}/{articulo}")
    public Integer calcularLibres(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return getBusiness().calcularLibres(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    /**
     * Devuelve el número total de equipos sin referencia.
     */
    @GetMapping(path = "/calcularSinReferencia/{almacen}/{articulo}")
    public Integer calcularSinReferencia(@PathVariable Long almacen, @PathVariable Long articulo) {
        try {
            return getBusiness().calcularSinReferencia(new IVStocksCCDTO(new IVAlmacenCCDTO(almacen), new IVArticulosCCDTO(articulo)));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
