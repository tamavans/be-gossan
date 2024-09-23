package es.gossan.be.system.controller;

import org.apache.hc.core5.http.HttpStatus;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.lucene.business.ILuceneIncidenceBusiness;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.dto.lucene.IndexAllStatusDTO;
import es.gossan.common.utils.BEURI;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_LUCENE_INCIDENCE_INDEX)
public class ControllerLuceneIncidenceBusinessIndex {

    private static Logger logger = LoggerFactory.getLogger(ControllerLuceneIncidenceBusinessIndex.class);

    @Autowired
    private ILuceneIncidenceBusiness luceneIncidenceBusiness;
    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;

    public ControllerLuceneIncidenceBusinessIndex() {
        // No hacemos nada
    }

    @ApiOperation(value = "Crea el índice con todas las incidencias", notes = "Si ya existe un índice, la operación eliminará el índice actual. Es posible seguir operando en el sistema mientras se crea el índice, aunque no estarán disponibles el total de las incidencias")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_UNPROCESSABLE_ENTITY, message = "La estructura de la petición es correcta, pero semánticamente no, el servicio ofrecerá el detalle del error el cuerpo de la respuesta."), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/all")
    public void all() {
        try {
            luceneIncidenceBusiness.indexAll();
        } catch (RuleException e) {
            logger.warn(e.getMessage(), e);
            throw new UnprocessableEntity(e.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Añade al índice la incidencia indicada")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/{codIncidencia}")
    public void create(@ApiParam(value = "Identificador de la incidencia a añadir en el índice") @PathVariable Long codIncidencia) {
        try {
            luceneIncidenceBusiness.createDocument(incidenciasPasosSPBusiness.find(new IncidenciasPasosSPDTO(codIncidencia)).get(0));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Actualiza la incidencia indicada en el índice")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PutMapping(path = "/{codIncidencia}")
    public void update(@ApiParam(value = "Identificador de la incidencia a modificar en el índice") @PathVariable Long codIncidencia) {
        try {
            luceneIncidenceBusiness.updateDocument(incidenciasPasosSPBusiness.find(new IncidenciasPasosSPDTO(codIncidencia)).get(0));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Elimina la incidencia indicada del índice")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_BAD_REQUEST, message = "La petición no es correcta"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @DeleteMapping(path = "/{codIncidencia}")
    public void delete(@ApiParam(value = "Identificador de la incidencia a eliminar del índice") @PathVariable Long codIncidencia) {
        try {
            luceneIncidenceBusiness.deleteDocument(codIncidencia);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Devuelve el estado del proceso de indexación total")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/all/status")
    public IndexAllStatusDTO allStatus() {
        try {
            return luceneIncidenceBusiness.getIndexAllStatus();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Detiene el proceso de indexación total")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @PostMapping(path = "/all/stop")
    public void allStop() {
        try {
            luceneIncidenceBusiness.indexAllStop();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @ApiOperation(value = "Indica si está activa la indexación de incidencias en Lucene")
    @ApiResponses(value = { //
            @ApiResponse(code = HttpStatus.SC_OK, message = "Ok"), //
            @ApiResponse(code = HttpStatus.SC_FORBIDDEN, message = "Sin permiso"), //
            @ApiResponse(code = HttpStatus.SC_INTERNAL_SERVER_ERROR, message = "Error interno") })
    @GetMapping(path = "/isActiveLucene")
    public boolean isActiveLucene() {
        try {
            return luceneIncidenceBusiness.isActiveLucene();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
