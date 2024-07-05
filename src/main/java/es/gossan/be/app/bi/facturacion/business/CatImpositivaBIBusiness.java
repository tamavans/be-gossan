package es.gossan.be.app.bi.facturacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.CatImpositivaBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.CatImpositivaBIDTO;

@Component("catImpositivaBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class CatImpositivaBIBusiness extends AdapterBasicBusiness<CatImpositivaBIDTO, CatImpositivaBIMapper> implements ICatImpositivaBIBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -6078333675004566442L;

    @Override
    @Autowired(required = true)
    public void setDao(CatImpositivaBIMapper catImpositivaBIDAO) {
        super.setDao(catImpositivaBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CatImpositivaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeCreate(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha implementado esta operación");
    }

    @Override
    protected void beforeDelete(CatImpositivaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha implementado esta operación");
    }

    @Override
    protected void beforeModify(CatImpositivaBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeModify(dto);
        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se ha implementado esta operación");
    }
}
