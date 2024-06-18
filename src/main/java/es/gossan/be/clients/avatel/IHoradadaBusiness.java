package es.gossan.be.clients.avatel;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.clients.horadada.ContratarInternetPorDiaDTO;

public interface IHoradadaBusiness {

    void contratarInternetPorDia(ContratarInternetPorDiaDTO dto) throws RuleException, BusinessException, ApiException;

    void activarInternetPorDia() throws RuleException, BusinessException, ApiException;
}
