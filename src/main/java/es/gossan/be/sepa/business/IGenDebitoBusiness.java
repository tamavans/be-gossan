package es.gossan.be.sepa.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.co.cobros.GenDebitoDTO;

public interface IGenDebitoBusiness {

    void doRemesa(GenDebitoDTO dto) throws BusinessException, RuleException;
}
