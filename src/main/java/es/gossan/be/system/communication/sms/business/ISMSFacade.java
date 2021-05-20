package es.gossan.be.system.communication.sms.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.sms.SMSDTO;

public interface ISMSFacade {

    /**
     * realiza el envio de sms
     * 
     * @param smsdto
     * @throws BusinessException
     */

    void enviar(SMSDTO smsdto) throws BusinessException, RuleException;

    /**
     * consulta el credito
     * 
     * @param smsdto
     * @return
     * @throws BusinessException
     */
    SMSDTO consulta() throws BusinessException, RuleException;
}
