package es.gossan.be.app.cc.controllers;

import java.util.List;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.cc.almacen.business.IIVAlmacenCCBusiness;
import es.gossan.kernel.app.cc.almacen.mapper.IVAlmacenCCMapper;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.almacen.IVAlmacenCCDTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CC.CONTROLLER_CC_IVALMACEN)
public class ControllerCCIVAlmacen extends BasicController<IVAlmacenCCDTO, IVAlmacenCCMapper, IIVAlmacenCCBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCCIVAlmacen.class);

    @Autowired
    @Override
    protected void setBusiness(IIVAlmacenCCBusiness ivAlmacenCCBusiness) {
        super.setBusiness(ivAlmacenCCBusiness);
    }

    @Override
    protected IVAlmacenCCDTO getObjectFor(Long id) {
        return new IVAlmacenCCDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // TO-DO Crear DTO específico para este método, para que el DTO del almacén no devuelva un código de artículo
    // TO-DO Renombrar método bien, en lugar de Aticulo, Articulo
    @ApiOperation(value = "Obtiene el listado de almacenes por artículo, según el código de artículo proporcionado")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/obtenerAlmacenesPorAticulo/{codArticulo}")
    public List<IVAlmacenCCDTO> obtenerAlmacenesPorAticulo(@PathVariable Long codArticulo) {
        try {
            IVAlmacenCCDTO criteria = new IVAlmacenCCDTO();
            criteria.setCodArticulo(codArticulo);
            return getBusiness().obtenerAlmacenesPorAticulo(criteria);
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            getLogger().error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
