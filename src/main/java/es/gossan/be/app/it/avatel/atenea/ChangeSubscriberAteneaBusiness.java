package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

public interface ChangeSubscriberAteneaBusiness extends Serializable {

    public void changeCustomer(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;
}
