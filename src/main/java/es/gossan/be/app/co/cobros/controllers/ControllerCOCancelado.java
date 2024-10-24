package es.gossan.be.app.co.cobros.controllers;

import java.util.List;

import org.apache.http.HttpStatus;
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

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<CanceladoCODTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CanceladoCODTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public CanceladoCODTO create(CanceladoCODTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CanceladoCODTO update(CanceladoCODTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public CanceladoCODTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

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
            managerException(e);

            throw new IllegalStateException();
        }
    }

}
