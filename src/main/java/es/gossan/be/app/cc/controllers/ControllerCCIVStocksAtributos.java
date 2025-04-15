package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.api.cc.almacen.IVStocksAtributosUpdateCodAbonadoDTO;
import es.gossan.common.dto.api.cc.almacen.IVStocksAtributosUpdateTxtAtributoDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVStocksAtributosCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVStocksAtributosCCMapper;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS)
public class ControllerCCIVStocksAtributos extends BasicController<IVStocksAtributosCCDTO, IVStocksAtributosCCMapper, IIVStocksAtributosCCBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVStocksAtributos.class);

    @Override
    @Autowired
    public void setBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        super.setBusiness(ivStocksAtributosCCBusiness);
    }

    @Override
    protected IVStocksAtributosCCDTO getObjectFor(Long id) {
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
    public IVStocksAtributosCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public IVStocksAtributosCCDTO create(IVStocksAtributosCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVStocksAtributosCCDTO update(IVStocksAtributosCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVStocksAtributosCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @ApiOperation(value = "Devuelve una entidad correspondiente a los IDs indicados")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PatchMapping(path = "/{almacen}/{articulo}/{codSec}")
    public List<IVStocksAtributosCCDTO> updateAlmacenArticuloCodSec(@PathVariable Long articulo, @PathVariable Long almacen,
            @PathVariable Long codSec, @RequestBody IVStocksAtributosUpdateCodAbonadoDTO codAbonadoDTO) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(almacen, articulo));
            filtro.setCodSeq(codSec);
            return getBusiness().updateCodAbonado(filtro, codAbonadoDTO.getCodAbonado());
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @PatchMapping(path = "/{almacen}/{articulo}/{codSec}/{codAtributo}")
    public IVStocksAtributosCCDTO updateAlmacenArticuloCodSecCodAtributo(@PathVariable Long articulo, @PathVariable Long almacen,
            @PathVariable Long codSec, @PathVariable Long codAtributo, @RequestBody IVStocksAtributosUpdateTxtAtributoDTO txtAtributoDTO) {
        try {
            IVStocksAtributosCCDTO stockAtributos = new IVStocksAtributosCCDTO();
            stockAtributos.setStock(new IVStocksCCDTO(almacen, articulo));
            stockAtributos.setCodSeq(codSec);
            stockAtributos.setCodAtributo(codAtributo);
            stockAtributos.setTxtAtributo(txtAtributoDTO.getTxtAtributo());
            return getBusiness().updateTxtAtributo(stockAtributos);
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
    @DeleteMapping(path = "/{almacen}/{articulo}/{codSec}")
    public void deleteAlmacenArticuloCodSec(@PathVariable Long articulo, @PathVariable Long almacen, @PathVariable Long codSec) {
        try {
            IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
            dto.setStock(new IVStocksCCDTO(almacen, articulo));
            dto.setCodSeq(codSec);
            getBusiness().delete(dto);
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
    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<IVStocksAtributosCCDTO> list) {
        try {
            getBusiness().modifyAll(list);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/findByArticulo/{codArticulo}")
    public List<IVStocksAtributosCCDTO> findByArticulo(@PathVariable Long codArticulo) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            return getBusiness().findByArticulo(filtro);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerTelefonos/{codArticulo}")
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(@PathVariable Long codArticulo) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            return getBusiness().obtenerTelefonos(filtro);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/obtenerTelefonos/{codArticulo}/{codAbonado}")
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(@PathVariable Long codArticulo, @PathVariable Long codAbonado) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            filtro.setCodAbonado(codAbonado);
            return getBusiness().obtenerTelefonos(filtro);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
