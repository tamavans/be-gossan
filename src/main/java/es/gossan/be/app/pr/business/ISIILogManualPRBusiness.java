package es.gossan.be.app.pr.business;

import es.gossan.be.app.pr.mapper.SIILogManualPRMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.aeat.SIILogManualPRDTO;
import es.gossan.common.dto.core.StreamDTO;

/**
 * 
 * @author jmsanchez
 *
 */
public interface ISIILogManualPRBusiness extends IBasicBusiness<SIILogManualPRDTO, SIILogManualPRMapper> {

    StreamDTO recoverFile(SIILogManualPRDTO dto) throws RuleException, BusinessException, ApiException;

}