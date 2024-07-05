package es.gossan.be.app.bi.facturacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.FacturaAbonadoBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.FacturaAbonadoBIDTO;

@Component("facturaAbonadoBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaAbonadoBIBusiness extends AdapterBasicBusiness<FacturaAbonadoBIDTO, FacturaAbonadoBIMapper> implements IFacturaAbonadoBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 511723823421987107L;

    @Override
    @Autowired(required = true)
    public void setDao(FacturaAbonadoBIMapper facturaAbonadoBIDAO) {
        super.setDao(facturaAbonadoBIDAO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(FacturaAbonadoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getFactura() == null && dto.getFactura().getId() != null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }
}