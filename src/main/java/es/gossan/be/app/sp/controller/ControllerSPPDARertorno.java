package es.gossan.be.app.sp.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.sp.incidencias.business.IPDARertornoSPBusiness;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_PDARERTORNO)
public class ControllerSPPDARertorno {

    private static final Logger logger = LoggerFactory.getLogger(ControllerSPPDARertorno.class);

    private IPDARertornoSPBusiness pdaRertornoSPBusiness;

    @GetMapping(path = "/obtenerPDARetornoParteTrabajo/{codIncidencia}/{codSeq}")
    public List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(@PathVariable long codIncidencia, @PathVariable long codSeq) {
        try {
            PDARertornoSPDTO dto = new PDARertornoSPDTO();
            dto.setCodIncidencia(codIncidencia);
            dto.setCodSeq(codSeq);
            return pdaRertornoSPBusiness.obtenerPDARetornoParteTrabajo(dto);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
