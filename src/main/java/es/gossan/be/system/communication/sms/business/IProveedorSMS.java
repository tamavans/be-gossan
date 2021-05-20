package es.gossan.be.system.communication.sms.business;

import java.util.List;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IProveedorSMS {

    /**
     * consulta los créditos disponibles
     * 
     * @return
     * @throws BusinessException
     */
    List<String> consultaCreditos() throws BusinessException, RuleException;

    /**
     * Envia el mensaje de sms
     * 
     * @param destinatario
     * @param mensaje
     * @throws BusinessException
     */
    void enviarSMS(String destinatario, String mensaje, boolean certificado) throws BusinessException, RuleException;
}
