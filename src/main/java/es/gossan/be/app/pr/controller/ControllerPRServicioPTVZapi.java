package es.gossan.be.app.pr.controller;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.pr.business.IServicioPTVZapiPRBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.pr.ServicioPTVZapiPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_SERVICIO_PTV_ZAPI)
public class ControllerPRServicioPTVZapi {

    private static final Logger logger = Logger.getLogger(ControllerPRServicioPTVZapi.class);

    @Autowired
    private IServicioPTVZapiPRBusiness servicioPTVZapiPRBusiness;

    @RequestMapping(path = "/", method = RequestMethod.GET)
    public List<ServicioPTVZapiPRDTO> obtenerTodos() {

        List<ServicioPTVZapiPRDTO> list = null;
        try {
            list = servicioPTVZapiPRBusiness.findAll(null);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
        return list;
    }
}
