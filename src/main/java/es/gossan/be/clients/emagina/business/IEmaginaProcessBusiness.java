package es.gossan.be.clients.emagina.business;

import es.gossan.be.clients.emagina.dto.RecepcionConfirmacionContrato;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IEmaginaProcessBusiness {

    void confirmarContrato(RecepcionConfirmacionContrato dto) throws RuleException, BusinessException, ApiException;

    void instalacionTVUP(Long codCliente) throws RuleException, BusinessException, ApiException;

}
