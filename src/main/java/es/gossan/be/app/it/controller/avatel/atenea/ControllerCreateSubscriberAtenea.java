package es.gossan.be.app.it.controller.avatel.atenea;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.it.atenea.CreateSubscriberAtenea;
import es.gossan.common.dto.app.it.atenea.FixSubscriberAtenea;
import es.gossan.kernel.app.it.avatel.atenea.CreateSubscriberAteneaBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/create-subscriber")
public class ControllerCreateSubscriberAtenea {

    private Logger logger = LoggerFactory.getLogger(ControllerCreateSubscriberAtenea.class);

    @Autowired
    private CreateSubscriberAteneaBusiness createSubscriberAteneaBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping("/")
    public void create(@RequestBody CreateSubscriberAtenea createSubscriberAtenea) {
        try {
            createSubscriberAteneaBusiness.create(createSubscriberAtenea.getSubscriber(),
                    createSubscriberAtenea.getAteneaLine() != null ? createSubscriberAtenea.getAteneaLine()
                            : createSubscriberAtenea.getAdditionalLine());
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping("/fix")
    public void create(@RequestBody FixSubscriberAtenea createSubscriberAtenea) {
        try {
            createSubscriberAteneaBusiness.fixSubscriber(createSubscriberAtenea.getSubscriber(), createSubscriberAtenea.getFixedOrderId());
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
