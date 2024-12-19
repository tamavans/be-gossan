package es.gossan.be.app.it.controller.avatel.atenea;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.it.avatel.atenea.IRetryCreateLineAteneaBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/retry-create-subscriber")
public class ControllerRetryCreateSubscriberAtenea {

    private Logger logger = LoggerFactory.getLogger(ControllerRetryCreateSubscriberAtenea.class);

    @Autowired
    private IRetryCreateLineAteneaBusiness retryCreateLineAteneaBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping("/{customerId}/{subscriberId}")
    public void retry(@PathVariable long customerId, @PathVariable long subscriberId) {
        try {
            retryCreateLineAteneaBusiness.send(customerId, subscriberId);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
