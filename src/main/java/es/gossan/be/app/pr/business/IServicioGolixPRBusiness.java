package es.gossan.be.app.pr.business;

import java.util.List;

import es.gossan.be.app.pr.mapper.ServicioGolixPRMapper;
import es.gossan.kernel.core.IBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.ServicioGolixPRDTO;

public interface IServicioGolixPRBusiness extends IBasicBusiness<ServicioGolixPRDTO, ServicioGolixPRMapper> {

    void modifyAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException;

    void createAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException;

    void deleteAll(List<ServicioGolixPRDTO> dto) throws BusinessException, RuleException, ApiException;

}