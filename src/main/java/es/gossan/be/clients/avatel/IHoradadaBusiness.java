package es.gossan.be.clients.avatel;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.clients.horadada.ContratarInternetPorDiaDTO;

public interface IHoradadaBusiness {

    void contratarInternetPorDia(ContratarInternetPorDiaDTO dto) throws RuleException, BusinessException, ApiException;

    void activarInternetPorDia() throws RuleException, BusinessException, ApiException;
}
