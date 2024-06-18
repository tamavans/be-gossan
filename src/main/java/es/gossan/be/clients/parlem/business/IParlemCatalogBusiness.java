package es.gossan.be.clients.parlem.business;

import java.io.Serializable;

import es.gossan.be.clients.parlem.dto.controller.CatalogConfigResponseDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IParlemCatalogBusiness extends Serializable {

    void sincronizar() throws BusinessException;

    CatalogConfigResponseDTO configuracion(String pimBusinessKey) throws BusinessException, RuleException, ApiException;
}
