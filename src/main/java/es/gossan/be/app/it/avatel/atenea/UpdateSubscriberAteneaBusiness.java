package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;
import es.gossan.it.atenea.model.line.update.UpdateLine;

public interface UpdateSubscriberAteneaBusiness extends Serializable {

    void update(AbonadosCCDTO subscriber, UpdateLine updatePackageAtenea) throws RuleException, BusinessException, ApiException;
}
