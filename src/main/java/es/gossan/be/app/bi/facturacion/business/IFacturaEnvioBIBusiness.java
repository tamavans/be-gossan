package es.gossan.be.app.bi.facturacion.business;

import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.security.dto.GosUserDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.bi.facturacion.FacturaEnvioDTO;

public interface IFacturaEnvioBIBusiness {

    void enviarFactura(FacturaBIDTO dto, String mailNotificacion, GosUserDTO gosUserDTO) throws BusinessException, RuleException, ApiException;

    void envioFacturaDesdeFichero(FacturaEnvioDTO data, GosUserDTO gosUserDTO) throws BusinessException, RuleException, ApiException;
}
