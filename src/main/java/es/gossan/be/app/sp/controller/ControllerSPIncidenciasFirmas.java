package es.gossan.be.app.sp.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;

import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasFirmasSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IIncidenciasFirmasSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.IncidenciasFirmasSPMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIASFIRMAS)
public class ControllerSPIncidenciasFirmas extends BasicController<IncidenciasFirmasSPDTO, IncidenciasFirmasSPMapper, IIncidenciasFirmasSPBusiness> {

    private Logger logger = LoggerFactory.getLogger(ControllerSPIncidenciasFirmas.class);

    @Override
    @Autowired
    public void setBusiness(IIncidenciasFirmasSPBusiness incidenciasFirmasSPBusiness) {
        super.setBusiness(incidenciasFirmasSPBusiness);
    }

    @Override
    protected IncidenciasFirmasSPDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<IncidenciasFirmasSPDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasFirmasSPDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    // search

    @ApiIgnore
    @Override
    public IncidenciasFirmasSPDTO create(IncidenciasFirmasSPDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasFirmasSPDTO update(IncidenciasFirmasSPDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public IncidenciasFirmasSPDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

}
