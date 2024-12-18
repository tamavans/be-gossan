package es.gossan.be.app.it.verifactu;

import es.gossan.common.dto.app.it.verifactu.ComunicacionVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface IProcesarRespuestaBusiness {

    void doAction(ComunicacionVFDTO comunicacion) throws BusinessException, RuleException, ApiException;

}
