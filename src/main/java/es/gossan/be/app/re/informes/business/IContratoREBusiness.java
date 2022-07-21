package es.gossan.be.app.re.informes.business;

import java.io.Serializable;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.re.informes.ContratoREDTO;
import es.gossan.common.dto.core.StreamDTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IContratoREBusiness extends Serializable {

    StreamDTO imprimeContrato(ContratoREDTO dto) throws RuleException, BusinessException, ApiException;

}
