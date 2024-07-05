package es.gossan.be.app.pr.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.IPDLogPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.pr.IPDLogPRDTO;
import es.gossan.common.utils.UtilsEnum;

@Component("ipdLogPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class IPDLogPRBusiness extends AdapterBasicBusiness<IPDLogPRDTO, IPDLogPRMapper> implements IIPDLogPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1772641254481507376L;

    @Override
    @Autowired(required = true)
    public void setDao(IPDLogPRMapper ipdLogPRDAO) {
        super.setDao(ipdLogPRDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(IPDLogPRDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(dto.getFecDesde()));
        dto.setFecHasta(UtilsEnum.instance.limpiarFecha(dto.getFecHasta()));
    }

}