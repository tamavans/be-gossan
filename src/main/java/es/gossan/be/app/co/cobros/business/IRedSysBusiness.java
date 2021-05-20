package es.gossan.be.app.co.cobros.business;

import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.app.co.cobros.CarteraCODTO;
import es.gossan.common.dto.app.co.cobros.PayDTO;
import es.gossan.common.dto.app.co.cobros.RedSysResponseDTO;

public interface IRedSysBusiness {

    PayDTO genPayWithSign(FacturaBIDTO factura) throws RuleException, BusinessException;

    void sendPayEmailSms(CarteraCODTO cartera) throws RuleException, BusinessException;

    CarteraCODTO processPaySign(RedSysResponseDTO dto) throws RuleException, BusinessException;

    PayDTO genCreateReferenceWithSign(ClienteCCDTO cliente) throws RuleException, BusinessException;

    void deleteReference(ClienteCCDTO cliente) throws RuleException, BusinessException;

    void sendCharge(CarteraCODTO cartera) throws RuleException, BusinessException;

    PayDTO genPayWithSign(FacturaBIDTO f, boolean forBizum) throws RuleException, BusinessException;

}
