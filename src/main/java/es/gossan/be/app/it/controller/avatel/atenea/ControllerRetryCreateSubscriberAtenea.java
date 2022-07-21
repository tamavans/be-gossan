package es.gossan.be.app.it.controller.avatel.atenea;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.avatel.atenea.RetryCreateLineAteneaBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/retry-create-subscriber")
public class ControllerRetryCreateSubscriberAtenea {

    private Logger logger = Logger.getLogger(ControllerRetryCreateSubscriberAtenea.class);

    @Autowired
    private RetryCreateLineAteneaBusiness retryCreateLineAteneaBusiness;

    @PostMapping("/{customerId}/{subscriberId}")
    public void retry(@PathVariable long customerId, @PathVariable long subscriberId) {
        try {
            retryCreateLineAteneaBusiness.send(customerId, subscriberId);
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
