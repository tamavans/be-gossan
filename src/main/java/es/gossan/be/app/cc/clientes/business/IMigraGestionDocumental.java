package es.gossan.be.app.cc.clientes.business;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.clientes.MigraGestionDocumentalCCDTO;

public interface IMigraGestionDocumental {

    void migra(MigraGestionDocumentalCCDTO filtroMigracion) throws RuleException, BusinessException, ApiException;
}
