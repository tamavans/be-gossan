package es.gossan.be.clients.parlem.business;

import java.io.Serializable;

import es.gossan.be.clients.parlem.dto.AplicarCambiosPimDTO;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IParlemPIMBusiness extends Serializable {

    void aplicarCambiosPim(AplicarCambiosPimDTO aplicarCambiosPim) throws BusinessException, RuleException, ApiException;
}
