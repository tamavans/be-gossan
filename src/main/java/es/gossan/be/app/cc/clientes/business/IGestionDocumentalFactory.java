package es.gossan.be.app.cc.clientes.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IGestionDocumentalFactory {

    IGestionDocumentalStrategy getStrategy() throws RuleException, BusinessException;

    IGestionDocumentalStrategy getStrategy(String strategy) throws RuleException, BusinessException;
}
