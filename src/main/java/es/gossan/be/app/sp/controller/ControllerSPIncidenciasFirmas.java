package es.gossan.be.app.sp.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.utils.BEURI;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.SP.CONTROLLER_SP_INCIDENCIASFIRMAS)
public class ControllerSPIncidenciasFirmas {

    private Logger logger = LoggerFactory.getLogger(ControllerSPIncidenciasFirmas.class);

    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;

    public ControllerSPIncidenciasFirmas() {
        // No hacemos nada
    }

    @PostMapping(path = "/search")
    public List<IncidenciasPasosSPDTO> search(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            return incidenciasPasosSPBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
