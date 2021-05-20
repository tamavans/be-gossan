package es.gossan.be.system.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.lucene.business.SearchLuceneIncidence;
import es.gossan.common.dto.app.sp.incidencias.IncidenciasPasosSPDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_LUCENE_INCIDENCE_SEARCH)
public class ControllerSearchLuceneIncidence {

    private static Logger logger = Logger.getLogger(ControllerGSParam.class);

    @Autowired(required = true)
    private SearchLuceneIncidence luceneIncidenceBusiness;

    public ControllerSearchLuceneIncidence() {
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public List<IncidenciasPasosSPDTO> search(@RequestBody IncidenciasPasosSPDTO query) {
        try {
            return luceneIncidenceBusiness.search(query);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
