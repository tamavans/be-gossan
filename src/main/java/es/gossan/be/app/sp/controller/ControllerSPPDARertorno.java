package es.gossan.be.app.sp.controller;

import java.util.List;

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
import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IPDARertornoSPBusiness;
import es.gossan.kernel.app.sp.incidencias.mapper.PDARertornoSPMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_PDARERTORNO)
public class ControllerSPPDARertorno extends BasicController<PDARertornoSPDTO, PDARertornoSPMapper, IPDARertornoSPBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerSPPDARertorno.class);

    @Override
    @Autowired
    public void setBusiness(IPDARertornoSPBusiness pdaRertornoSPBusiness) {
        super.setBusiness(pdaRertornoSPBusiness);
    }

    @Override
    protected PDARertornoSPDTO getObjectFor(Long id) {
        throw new IllegalStateException();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    // === Ignores ===

    @ApiIgnore
    @Override
    public List<PDARertornoSPDTO> obtenerTodos() {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PDARertornoSPDTO obtenerPorID(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public List<PDARertornoSPDTO> search(PDARertornoSPDTO dto) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PDARertornoSPDTO create(PDARertornoSPDTO newParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PDARertornoSPDTO update(PDARertornoSPDTO modifyParam) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public void delete(Long id) {
        throw new ServiceUnavailableException();
    }

    @ApiIgnore
    @Override
    public PDARertornoSPDTO updatePatch(Long id, JsonMergePatch jsonMerge) {
        throw new ServiceUnavailableException();
    }

    // === Propios ===

    @GetMapping(path = "/obtenerPDARetornoParteTrabajo/{codIncidencia}/{codSeq}")
    public List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(@PathVariable long codIncidencia, @PathVariable long codSeq) {
        try {
            PDARertornoSPDTO dto = new PDARertornoSPDTO();
            dto.setCodIncidencia(codIncidencia);
            dto.setCodSeq(codSeq);
            return getBusiness().obtenerPDARetornoParteTrabajo(dto);
        } catch (Exception e) {
            managerException(e);

            throw new IllegalStateException();
        }
    }
}
