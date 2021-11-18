package es.gossan.be.app.cc.abonados.business;

import es.gossan.be.app.cc.abonados.mapper.AbonadoGolixCCMapper;
import es.gossan.be.core.IBasicBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.cc.abonados.AbonadoGolixCCDTO;
import es.gossan.common.dto.app.cc.abonados.AbonadosCCDTO;

public interface IAbonadoGolixCCBusiness extends IBasicBusiness<AbonadoGolixCCDTO, AbonadoGolixCCMapper> {

    void abonadosCCBusinessBeforeCreate(AbonadosCCDTO dto) throws BusinessException, RuleException;

    void abonadosCCBusinessBeforeModify(AbonadosCCDTO dto, AbonadosCCDTO dtoOld) throws BusinessException, RuleException;

    void abonadosCCBusinessBeforeDelete(AbonadosCCDTO dto) throws BusinessException, RuleException;

    void abonadosCCBusinessAfterFindById(AbonadosCCDTO dto) throws BusinessException, RuleException;

}