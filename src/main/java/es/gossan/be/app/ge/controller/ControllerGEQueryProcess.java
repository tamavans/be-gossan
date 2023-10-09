package es.gossan.be.app.ge.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.ge.query.business.IQueryProcessGEBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.query.QueryProcessGEDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_QUERYPROCESS)
public class ControllerGEQueryProcess {

    private static Logger logger = Logger.getLogger(ControllerGEQueryProcess.class);

    @Autowired
    IQueryProcessGEBusiness queryProcessGEBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<QueryProcessGEDTO> obtenerTodos() {

        List<QueryProcessGEDTO> list = null;
        try {
            list = queryProcessGEBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }

}
