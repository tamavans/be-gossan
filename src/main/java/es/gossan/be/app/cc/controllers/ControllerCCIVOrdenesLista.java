package es.gossan.be.app.cc.controllers;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.cc.almacen.IVOrdenListaCCDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.cc.almacen.business.IIVOrdenListaCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVOrdenListaCCMapper;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVORDENESLISTA)
public class ControllerCCIVOrdenesLista extends BasicController<IVOrdenListaCCDTO, IVOrdenListaCCMapper, IIVOrdenListaCCBusiness> {
    private static Logger logger = LoggerFactory.getLogger(ControllerCCIVOrdenesLista.class);

    @Override
    @Autowired
    public void setBusiness(IIVOrdenListaCCBusiness ivOrdenListaCCBusiness) {
        super.setBusiness(ivOrdenListaCCBusiness);
    }

    @Override
    protected IVOrdenListaCCDTO getObjectFor(Long id) {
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
    public IVOrdenListaCCDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public IVOrdenListaCCDTO create(IVOrdenListaCCDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVOrdenListaCCDTO update(IVOrdenListaCCDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IVOrdenListaCCDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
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
    @GetMapping(path = "/{codOrden}/{codSeq}")
    public IVOrdenListaCCDTO obtenerPorOrdenCodSeq(@PathVariable Long codOrden, @PathVariable Long codSeq) {
        try {
            return getBusiness().findById(new IVOrdenListaCCDTO(codOrden, codSeq));
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
