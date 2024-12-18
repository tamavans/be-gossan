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
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.app.it.avatel.atenea.IChangeSubscriberAteneaBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/action/change-subscriber")
public class ControllerChangeSubscriberAtenea {

    private Logger logger = LoggerFactory.getLogger(ControllerChangeSubscriberAtenea.class);

    @Autowired
    private IChangeSubscriberAteneaBusiness changeSubscriberAteneaBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping("/")
    public void create(@RequestBody AbonadosCCDTO subscriber) {
        try {
            changeSubscriberAteneaBusiness.changeCustomer(subscriber);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
