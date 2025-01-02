package es.gossan.be.clients.parlem.business;

import java.io.Serializable;

import es.gossan.kernel.clients.parlem.dto.ParlemCatalogPRDTO;

public interface IParlemCatalogSincronizeBusiness extends Serializable {

    void sincronize(ParlemCatalogPRDTO parlemCatalog);

}
