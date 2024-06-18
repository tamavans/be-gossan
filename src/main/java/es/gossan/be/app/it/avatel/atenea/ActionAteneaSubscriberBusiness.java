package es.gossan.be.app.it.avatel.atenea;

import java.io.Serializable;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

public interface ActionAteneaSubscriberBusiness extends Serializable {

    void cancelNewLine(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void cancelPortability(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void lockNonPayment(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void lockLost(AbonadosCCDTO subscriber) throws RuleException, BusinessException, ApiException;

    void unLockStatus(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

    void cancelMigration(AbonadosCCDTO subscriber) throws RuleException, BusinessException;

}
