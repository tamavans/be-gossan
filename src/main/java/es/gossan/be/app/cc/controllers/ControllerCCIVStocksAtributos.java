package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.cc.almacen.business.IIVStocksAtributosCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.api.cc.almacen.IVStocksAtributosUpdateCodAbonadoDTO;
import es.gossan.common.dto.api.cc.almacen.IVStocksAtributosUpdateTxtAtributoDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksAtributosCCDTO;
import es.gossan.common.dto.app.cc.almacen.IVStocksCCDTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVSTOCKSATRIBUTOS)
public class ControllerCCIVStocksAtributos {

    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVStocksAtributos.class);

    @Autowired
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;

    @ApiOperation(value = "Devuelve un listado con todas las entidades")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/")
    public List<IVStocksAtributosCCDTO> obtenerTodos() {

        List<IVStocksAtributosCCDTO> list = null;
        try {
            list = ivStocksAtributosCCBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

    @ApiOperation(value = "Devuelve un listado de entidades según un criterio de búsqueda")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/search")
    public List<IVStocksAtributosCCDTO> search(@RequestBody IVStocksAtributosCCDTO dto) {
        try {
            return ivStocksAtributosCCBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Devuelve una entidad correspondiente a los IDs indicados")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_NOT_FOUND, message = "Recurso no encontrado"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PatchMapping(path = "/{almacen}/{articulo}/{codSec}")
    public List<IVStocksAtributosCCDTO> updateCodAbonado(@PathVariable Long articulo, @PathVariable Long almacen, @PathVariable Long codSec,
            @RequestBody IVStocksAtributosUpdateCodAbonadoDTO codAbonadoDTO) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(almacen, articulo));
            filtro.setCodSeq(codSec);
            return ivStocksAtributosCCBusiness.updateCodAbonado(filtro, codAbonadoDTO.getCodAbonado());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PatchMapping(path = "/{almacen}/{articulo}/{codSec}/{codAtributo}")
    public IVStocksAtributosCCDTO updateTxtAtributo(@PathVariable Long articulo, @PathVariable Long almacen, @PathVariable Long codSec,
            @PathVariable Long codAtributo, @RequestBody IVStocksAtributosUpdateTxtAtributoDTO txtAtributoDTO) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(almacen, articulo));
            filtro.setCodSeq(codSec);
            filtro.setCodAtributo(codAtributo);
            return ivStocksAtributosCCBusiness.updateTxtAtributo(filtro, txtAtributoDTO.getTxtAtributo());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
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
    public void delete(@PathVariable Long articulo, @PathVariable Long almacen, @PathVariable Long codSec) {
        try {
            IVStocksAtributosCCDTO dto = new IVStocksAtributosCCDTO();
            dto.setStock(new IVStocksCCDTO(almacen, articulo));
            dto.setCodSeq(codSec);
            ivStocksAtributosCCBusiness.delete(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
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
    @PutMapping(path = "/modifyAll")
    public void modifyAll(@RequestBody List<IVStocksAtributosCCDTO> list) {

        try {
            ivStocksAtributosCCBusiness.modifyAll(list);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/findByArticulo/{codArticulo}")
    public List<IVStocksAtributosCCDTO> findByArticulo(@PathVariable Long codArticulo) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            return ivStocksAtributosCCBusiness.findByArticulo(filtro);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerTelefonos/{codArticulo}")
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(@PathVariable Long codArticulo) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            return ivStocksAtributosCCBusiness.obtenerTelefonos(filtro);
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerTelefonos/{codArticulo}/{codAbonado}")
    public List<IVStocksAtributosCCDTO> obtenerTelefonos(@PathVariable Long codArticulo, @PathVariable Long codAbonado) {
        try {
            IVStocksAtributosCCDTO filtro = new IVStocksAtributosCCDTO();
            filtro.setStock(new IVStocksCCDTO(null, codArticulo));
            filtro.setCodAbonado(codAbonado);
            return ivStocksAtributosCCBusiness.obtenerTelefonos(filtro);
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
