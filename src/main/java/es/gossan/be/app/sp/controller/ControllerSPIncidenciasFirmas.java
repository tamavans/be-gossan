package es.gossan.be.app.sp.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.sp.incidencias.business.IIncidenciasPasosSPBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping("/app/sp/incidencia-firma")
public class ControllerSPIncidenciasFirmas {

    private Logger logger = Logger.getLogger(ControllerSPIncidenciasFirmas.class);

    @Autowired
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;

    public ControllerSPIncidenciasFirmas() {
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<IncidenciasPasosSPDTO> search(@RequestBody IncidenciasPasosSPDTO dto) {
        try {
            return incidenciasPasosSPBusiness.find(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

}
