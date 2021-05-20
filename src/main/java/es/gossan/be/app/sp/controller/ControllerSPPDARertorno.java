package es.gossan.be.app.sp.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.incidencias.business.IPDARertornoSPBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.PDARertornoSPDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/sp/pda-retorno")
public class ControllerSPPDARertorno {

    private static final Logger logger = Logger.getLogger(ControllerSPPDARertorno.class);

    private IPDARertornoSPBusiness pdaRertornoSPBusiness;

    @RequestMapping(path = "/obtenerPDARetornoParteTrabajo/{codIncidencia}/{codSeq}", method = RequestMethod.GET)
    public List<PDARertornoSPDTO> obtenerPDARetornoParteTrabajo(@PathVariable long codIncidencia, @PathVariable long codSeq) {
        try {
            PDARertornoSPDTO dto = new PDARertornoSPDTO();
            dto.setCodIncidencia(codIncidencia);
            dto.setCodSeq(codSeq);
            return pdaRertornoSPBusiness.obtenerPDARetornoParteTrabajo(dto);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
