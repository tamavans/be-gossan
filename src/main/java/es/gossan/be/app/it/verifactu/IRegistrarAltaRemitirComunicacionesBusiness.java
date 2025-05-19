package es.gossan.be.app.it.verifactu;

import java.util.List;

import es.gossan.be.app.it.verifactu.IRemitirComunicacionBusiness.Response;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.VerifactuProcesoEnum;
import es.gossan.it.aeat.verifactu.service.ServiceException;
import es.gossan.kernel.app.it.verifactu.exceptions.TrazabilidadException;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IRegistrarAltaRemitirComunicacionesBusiness {

    public List<Response> doAction(EmpresaBIDTO empresa, VerifactuProcesoEnum proceso)
            throws BusinessException, RuleException, ApiException, TrazabilidadException, ServiceException;

}
