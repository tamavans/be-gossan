package es.gossan.be.clients.emagina.business;

import es.gossan.be.clients.emagina.dto.RecepcionConfirmacionContrato;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;

public interface IEmaginaProcessBusiness {

    void confirmarContrato(RecepcionConfirmacionContrato dto) throws RuleException, BusinessException;

    void instalacionTVUP(Long codCliente) throws RuleException, BusinessException;

    void contratarEmaginaTvNadal21(Long codCliente) throws RuleException, BusinessException;

    void controlEmaginaTvNadal21EnviarCorreoFinalizacion(long codAbonado) throws BusinessException, RuleException;

    void controlEmaginaTvNadal21EnviarCorreoProximaFinalizacion(long codAbonado) throws BusinessException, RuleException;

    void controlEmaginaTvNadal21ChangeEmagineTvPremiumPromoToEmaginaTvFree(long codAbonado) throws BusinessException, RuleException;

}
