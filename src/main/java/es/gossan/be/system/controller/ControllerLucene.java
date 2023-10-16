package es.gossan.be.system.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.lucene.business.IGosLuceneBusiness;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_LUCENE)
public class ControllerLucene {

    private static Logger logger = Logger.getLogger(ControllerLucene.class);

    @Autowired(required = true)
    private IGosLuceneBusiness gosLuceneBusiness;

    public ControllerLucene() {
    }

    @RequestMapping(path = "/search/{queryString}", method = RequestMethod.GET)
    public List<GosLuceneDataDTO> search(@PathVariable String queryString) {
        try {
            return gosLuceneBusiness.search(new GosLuceneQueryDTO(queryString));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/search", method = RequestMethod.POST)
    public List<GosLuceneDataDTO> search(@RequestBody GosLuceneQueryDTO query) {
        try {
            if (query.getFields() != null && query.getFields().length > 0)
                return gosLuceneBusiness.search(query, query.getFields());
            else
                return gosLuceneBusiness.search(query);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/index/all", method = RequestMethod.POST)
    public void indexAll() {
        try {
            gosLuceneBusiness.indexar();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
