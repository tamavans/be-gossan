package es.gossan.be.clients.parlem.business;

import java.io.Serializable;

import es.gossan.be.clients.parlem.dto.controller.CatalogConfigResponseDTO;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IParlemCatalogBusiness extends Serializable {

    void sincronizar() throws BusinessException;

    CatalogConfigResponseDTO configuracion(String pimBusinessKey) throws BusinessException, RuleException, ApiException;
}
