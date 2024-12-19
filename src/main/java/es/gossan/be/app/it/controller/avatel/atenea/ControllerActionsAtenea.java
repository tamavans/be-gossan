package es.gossan.be.app.it.controller.avatel.atenea;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.kernel.app.it.avatel.atenea.IActionAteneaSubscriberBusiness;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/action")
public class ControllerActionsAtenea {

    private Logger logger = LoggerFactory.getLogger(ControllerActionsAtenea.class);

    @Autowired
    private IActionAteneaSubscriberBusiness actionAteneaSubscriberBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping("/cancel-new-line")
    public void cancelNewLine(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.cancelNewLine(subscriber);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping("/cancel-portability")
    public void cancelPortability(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.cancelPortability(subscriber);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping("/lock-non-payment")
    public void lockNonPayment(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.lockNonPayment(subscriber);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping("/lock-lost")
    public void lockLost(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.lockLost(subscriber);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping("/unlock-status")
    public void unLockStatus(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.unLockStatus(subscriber);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping("/cancel-migration/{subscriberId}")
    public void cancelMigration(@PathVariable Long subscriberId) {
        try {
            actionAteneaSubscriberBusiness.cancelMigration(new AbonadosCCDTO(subscriberId));
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
