package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.commons.lang3.NotImplementedException;
import org.apache.http.HttpStatus;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.co.cobros.CanceladoCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.ICanceladoCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.CanceladoCOMapper;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CANCELADO)
public class ControllerCOCancelado extends BasicController<CanceladoCODTO, CanceladoCOMapper, ICanceladoCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOCancelado.class);

    @Autowired
    private ICanceladoCOBusiness canceladoCOBusiness;

    @Autowired
    @Override
    protected void setBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        super.setBusiness(canceladoCOBusiness);
    }

    @Override
    protected CanceladoCODTO getObjectFor(Long id) {
        return new CanceladoCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/")
    public List<CanceladoCODTO> obtenerTodos() {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    @GetMapping(path = "/{id}")
    public CanceladoCODTO obtenerPorID(Long id) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    @PostMapping(path = "/")
    public CanceladoCODTO create(CanceladoCODTO newParam) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    @PutMapping(path = "/")
    public CanceladoCODTO update(CanceladoCODTO modifyParam) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    @DeleteMapping(path = "/{id}")
    public void delete(Long id) {
        throw new NotImplementedException();
    }

    @ApiIgnore
    @Override
    @PatchMapping(path = "/{id}", consumes = "application/merge-patch+json")
    public CanceladoCODTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new NotImplementedException();
    }

    @ApiOperation(value = "Devuelve el total de deuda cancelada")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/totalDeudaCancelada/{codCliente}")
    public Double totalDeudaCancelada(@PathVariable Long codCliente) {
        try {
            CanceladoCODTO filtro = new CanceladoCODTO();
            filtro.setCodCliente(codCliente);
            return canceladoCOBusiness.totalDeudaCancelada(filtro);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

}
