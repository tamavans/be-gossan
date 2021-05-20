package es.gossan.be.app.pr.business;

import java.util.List;

import es.gossan.be.app.pr.mapper.PaqueteServicioGolixPRMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.PaqueteServicioGolixPRDTO;

public interface IPaqueteServicioGolixPRBusiness extends IBasicBusiness<PaqueteServicioGolixPRDTO, PaqueteServicioGolixPRMapper> {

    void modifyAll(List<PaqueteServicioGolixPRDTO> dto) throws BusinessException, RuleException;

    void createAll(List<PaqueteServicioGolixPRDTO> dto) throws BusinessException, RuleException;

}