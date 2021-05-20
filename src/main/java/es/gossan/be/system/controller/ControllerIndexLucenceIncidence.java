package es.gossan.be.system.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.lucene.business.IndexLuceneIncidenceBusiness;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_LUCENE_INCIDENCE_INDEX)
public class ControllerIndexLucenceIncidence {

    private static Logger logger = Logger.getLogger(ControllerGSParam.class);

    @Autowired(required = true)
    private IndexLuceneIncidenceBusiness indexLuceneIncidenceBusiness;

    public ControllerIndexLucenceIncidence() {
    }

    @RequestMapping(path = "/all", method = RequestMethod.POST)
    public void indexAll() {
        try {
            indexLuceneIncidenceBusiness.indexAll();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/{days}", method = RequestMethod.POST)
    public void indexLastDays(int days) {
        try {
            indexLuceneIncidenceBusiness.indexAll();
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
