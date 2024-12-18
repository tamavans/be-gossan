package es.gossan.be.app.it.verifactu;

import es.gossan.common.dto.app.bi.facturacion.FacturaBIDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IRegistrarBusiness {

    void doAction(FacturaBIDTO factura, VerifactuProcesoEnum proceso) throws BusinessException, RuleException, ApiException, TrazabilidadException;

}
