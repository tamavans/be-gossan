package es.gossan.be.app.it.verifactu;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IGenerarComunicacionBusiness {

    ComunicacionVFDTO doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso, List<RegistroVFDTO> listRegistroForComunicar,
            String refComunicacion, Boolean finRequerimiento) throws BusinessException, RuleException, ApiException;

}
