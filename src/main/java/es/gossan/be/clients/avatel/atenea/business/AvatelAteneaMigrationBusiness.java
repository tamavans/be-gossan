package es.gossan.be.clients.avatel.atenea.business;

import es.gossan.be.clients.avatel.atenea.dto.MigrationSubscriber;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface AvatelAteneaMigrationBusiness {

    void packageChange(MigrationSubscriber migrationData) throws RuleException, BusinessException, ApiException;
}
