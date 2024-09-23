package es.gossan.be.app.ge.controller;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.ge.query.business.IQueryProcessGEBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.ge.query.QueryProcessGEDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.GE.CONTROLLER_GE_QUERYPROCESS)
public class ControllerGEQueryProcess {

    private static Logger logger = LoggerFactory.getLogger(ControllerGEQueryProcess.class);

    @Autowired
    IQueryProcessGEBusiness queryProcessGEBusiness;

    @GetMapping(path = "/")
    public List<QueryProcessGEDTO> obtenerTodos() {

        List<QueryProcessGEDTO> list = null;
        try {
            list = queryProcessGEBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
        return list;
    }

}
