package es.gossan.be.system.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.kernel.system.lucene.business.IGosLuceneBusiness;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_LUCENE)
public class ControllerLucene {

    private static Logger logger = LoggerFactory.getLogger(ControllerLucene.class);

    @Autowired(required = true)
    private IGosLuceneBusiness gosLuceneBusiness;

    public ControllerLucene() {
        // No hacemos nada
    }

    @GetMapping(path = "/search/{queryString}")
    public List<GosLuceneDataDTO> search(@PathVariable String queryString) {
        try {
            return gosLuceneBusiness.search(new GosLuceneQueryDTO(queryString));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/search")
    public List<GosLuceneDataDTO> search(@RequestBody GosLuceneQueryDTO query) {
        try {
            if (query.getFields() != null && query.getFields().length > 0)
                return gosLuceneBusiness.search(query, query.getFields());
            else
                return gosLuceneBusiness.search(query);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/index/all")
    public void indexAll() {
        try {
            gosLuceneBusiness.indexar();
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
