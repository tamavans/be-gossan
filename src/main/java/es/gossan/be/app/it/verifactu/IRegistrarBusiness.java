package es.gossan.be.app.it.verifactu;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IRegistrarBusiness {

    List<RegistroVFDTO> doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException;

}
