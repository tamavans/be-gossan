package es.gossan.be.app.it.controller.avatel.atenea;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.avatel.atenea.CreateSubscriberAteneaBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.it.atenea.CreateSubscriberAtenea;
import es.gossan.common.dto.app.it.atenea.FixSubscriberAtenea;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/create-subscriber")
public class ControllerCreateSubscriberAtenea {

    private Logger logger = Logger.getLogger(ControllerCreateSubscriberAtenea.class);

    @Autowired
    private CreateSubscriberAteneaBusiness createSubscriberAteneaBusiness;

    @PostMapping("/")
    public void create(@RequestBody CreateSubscriberAtenea createSubscriberAtenea) {
        try {
            createSubscriberAteneaBusiness.create(createSubscriberAtenea.getSubscriber(),
                    createSubscriberAtenea.getAteneaLine() != null ? createSubscriberAtenea.getAteneaLine()
                            : createSubscriberAtenea.getAdditionalLine());
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        }
    }

    @PostMapping("/fix")
    public void create(@RequestBody FixSubscriberAtenea createSubscriberAtenea) {
        try {
            createSubscriberAteneaBusiness.fixSubscriber(createSubscriberAtenea.getSubscriber(), createSubscriberAtenea.getFixedOrderId());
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
