package es.gossan.be.app.it.verifactu;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.kernel.core.exceptions.BusinessException;

public interface IVerifactuModosTrabajoEventosVFBusiness {

    void crearEvento(EmpresaBIDTO empresa) throws BusinessException;

}
