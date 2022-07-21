package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.it.atenea.model.line.create.CreateSubscriberLine;

public interface CreateSubscriberAteneaBusiness extends Serializable {

    void create(AbonadosCCDTO subscriber, CreateSubscriberLine ateneaLine) throws RuleException, BusinessException, ApiException;

    void fixSubscriber(AbonadosCCDTO subscriber, String orderId) throws RuleException, BusinessException, ApiException;
}
