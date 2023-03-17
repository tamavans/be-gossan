package es.gossan.be.app.bi.facturacion.business;

import es.gossan.be.core.exceptions.BonoSocialException;

public interface IBonoSocialBIBusiness {

    BonoSocial getBonoSocial(Long clientId) throws BonoSocialException;

    boolean isActive() throws BonoSocialException;

}
