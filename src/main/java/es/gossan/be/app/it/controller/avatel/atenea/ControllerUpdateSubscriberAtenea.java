package es.gossan.be.app.it.controller.avatel.atenea;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.avatel.atenea.UpdateSubscriberAteneaBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.it.atenea.UpdateSubscriberAtenea;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/update-subscriber")
public class ControllerUpdateSubscriberAtenea {

    private Logger logger = Logger.getLogger(ControllerUpdateSubscriberAtenea.class);

    @Autowired
    private UpdateSubscriberAteneaBusiness updateSubscriberAteneaBusiness;

    @PostMapping("/")
    public void create(@RequestBody UpdateSubscriberAtenea updateSubscriberAtenea) {
        try {
            updateSubscriberAteneaBusiness.update(updateSubscriberAtenea.getSubscriber(), updateSubscriberAtenea.getUpdatePackageAtenea());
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
