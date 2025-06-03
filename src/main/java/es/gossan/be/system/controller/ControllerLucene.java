package es.gossan.be.system.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.lucene.GosLuceneDataDTO;
import es.gossan.common.dto.lucene.GosLuceneQueryDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.lucene.business.ILuceneClientBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_LUCENE)
public class ControllerLucene {

    private static Logger logger = LoggerFactory.getLogger(ControllerLucene.class);

    private final ILuceneClientBusiness luceneClientBusiness;
    private final IUtilsMessages utilsMessages;

    @Autowired
    public ControllerLucene( //
            ILuceneClientBusiness luceneClientBusiness, //
            IUtilsMessages utilsMessages //
    ) {
        super();
        this.luceneClientBusiness = luceneClientBusiness;
        this.utilsMessages = utilsMessages;
    }

    @GetMapping(path = "/search/{queryString}")
    public List<GosLuceneDataDTO> search(@PathVariable String queryString) {
        try {
            return luceneClientBusiness.search(new GosLuceneQueryDTO(queryString));
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/search")
    public List<GosLuceneDataDTO> search(@RequestBody GosLuceneQueryDTO query) {
        try {
            if (query.getFields() != null && query.getFields().length > 0)
                return luceneClientBusiness.search(query, query.getFields());
            else
                return luceneClientBusiness.search(query);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

}
