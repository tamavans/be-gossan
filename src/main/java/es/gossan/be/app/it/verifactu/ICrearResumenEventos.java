package es.gossan.be.app.it.verifactu;

import java.util.List;

import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;
import es.gossan.common.dto.app.it.verifactu.EventoVFDTO;
import es.gossan.common.dto.app.it.verifactu.RegistroVFDTO;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;

public interface ICrearResumenEventos {

    void doAction(EmpresaBIDTO empresa, List<EventoVFDTO> listEventos, List<RegistroVFDTO> listRegistros)
            throws BusinessException, RuleException, ApiException;

}
