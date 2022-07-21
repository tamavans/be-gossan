package es.gossan.be.app.it.controller.avatel.atenea;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.avatel.atenea.ChangeSubscriberAteneaBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/it/avatel/atenea/movil/action/change-subscriber")
public class ControllerChangeSubscriberAtenea {

    private Logger logger = Logger.getLogger(ControllerChangeSubscriberAtenea.class);

    @Autowired
    private ChangeSubscriberAteneaBusiness changeSubscriberAteneaBusiness;

    @PostMapping("/")
    public void create(@RequestBody AbonadosCCDTO subscriber) {
        try {
            changeSubscriberAteneaBusiness.changeCustomer(subscriber);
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
