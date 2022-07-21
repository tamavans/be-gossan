package es.gossan.be.app.it.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.masmovil.business.IMasMovilBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/telefonia/masmovil")
public class ControllerITMasMovil {

    private static final Logger logger = Logger.getLogger(ControllerITMasMovil.class);
    @Autowired
    private IMasMovilBusiness masMovilBusiness;

    @RequestMapping(method = RequestMethod.POST, path = "/post-alta-movil")
    public void procesarAltaNuevas() {
        try {
            masMovilBusiness.recuperarAltaNuevas();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @RequestMapping(method = RequestMethod.POST, path = "/post-port-movil")
    public void procesarPortabilidades() {
        try {
            masMovilBusiness.procesarPortabilidades();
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
