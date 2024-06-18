package es.gossan.be.clients.parlem.business;

import java.io.Serializable;

import es.gossan.be.clients.parlem.dto.crm.Customer;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IParlemCrmSellsBusiness extends Serializable {

    void create(Customer customer) throws RuleException, BusinessException, ApiException;

    void delete(String customerId) throws RuleException, BusinessException, ApiException;
}
