package es.gossan.be.app.pr.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.pr.business.IFelixTemplatePRBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.FelixTemplatePRDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/pr/felix-template")
public class ControllerPRFelixTemplate {

    private static Logger logger = Logger.getLogger(ControllerPRFelixTemplate.class);

    @Autowired
    private IFelixTemplatePRBusiness felixTemplatePRBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<FelixTemplatePRDTO> obtenerTodos() {
        try {
            return felixTemplatePRBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(path = "/save-all", method = RequestMethod.POST)
    public void save(@RequestBody List<FelixTemplatePRDTO> list) {
        try {
            felixTemplatePRBusiness.saveAll(list);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
