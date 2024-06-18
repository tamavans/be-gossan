package es.gossan.be.app.co.cobros.business;

import java.util.List;

import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.ErroresRecepcionCSBDTO;
import es.gossan.common.dto.app.bi.facturacion.GenCSBSEPADTO;

public interface IProcessDevolucionesBancariasBusiness {

    List<ErroresRecepcionCSBDTO> loadFromFile(GenCSBSEPADTO dto) throws RuleException, BusinessException, ApiException;
}
