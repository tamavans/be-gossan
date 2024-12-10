package es.gossan.be.system.controller;

import java.util.List;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.system.lucene.business.ILuceneIncidenceBusiness;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_LUCENE_INCIDENCE_SEARCH)
public class ControllerLuceneIncidenceBusinessSearch {

    private static Logger logger = LoggerFactory.getLogger(ControllerLuceneIncidenceBusinessSearch.class);

    @Autowired
    private ILuceneIncidenceBusiness luceneIncidenceBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    public ControllerLuceneIncidenceBusinessSearch() {
        // No hacemos nada
    }

    @ApiOperation(value = "Realiza la búsqueda de las incidencias atendiendo al filtro indicado")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/")
    public List<IncidenciasPasosSPDTO> search(@RequestBody IncidenciasPasosSPDTO query) {
        try {
            return luceneIncidenceBusiness.search(query);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @ApiOperation(value = "Indica si está activa la búsqueda de incidencias en Lucene")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/isActiveSearch")
    public boolean isActiveSearch() {
        try {
            return luceneIncidenceBusiness.isActiveSearch();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
