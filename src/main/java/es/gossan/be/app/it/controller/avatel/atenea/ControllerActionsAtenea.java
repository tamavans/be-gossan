package es.gossan.be.app.it.controller.avatel.atenea;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.avatel.atenea.ActionAteneaSubscriberBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/action")
public class ControllerActionsAtenea {

    private Logger logger = Logger.getLogger(ControllerActionsAtenea.class);

    @Autowired
    private ActionAteneaSubscriberBusiness actionAteneaSubscriberBusiness;

    @PostMapping("/cancel-new-line")
    public void cancelNewLine(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.cancelNewLine(subscriber);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping("/cancel-portability")
    public void cancelPortability(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.cancelPortability(subscriber);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping("/lock-non-payment")
    public void lockNonPayment(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.lockNonPayment(subscriber);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping("/lock-lost")
    public void lockLost(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.lockLost(subscriber);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping("/unlock-status")
    public void unLockStatus(@RequestBody AbonadosCCDTO subscriber) {
        try {
            actionAteneaSubscriberBusiness.unLockStatus(subscriber);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @PostMapping("/cancel-migration/{subscriberId}")
    public void cancelMigration(@PathVariable Long subscriberId) {
        try {
            actionAteneaSubscriberBusiness.cancelMigration(new AbonadosCCDTO(subscriberId));
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

}
