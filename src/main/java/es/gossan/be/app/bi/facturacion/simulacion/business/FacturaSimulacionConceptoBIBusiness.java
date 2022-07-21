package es.gossan.be.app.bi.facturacion.simulacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.simulacion.mapper.FacturaSimulacionConceptoBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.ApiException;
import es.gossan.be.core.exceptions.BusinessErrorCode;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.common.dto.app.bi.facturacion.simulacion.FacturaSimulacionConceptoBIDTO;

@Component("facturaSimulacionConceptoBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FacturaSimulacionConceptoBIBusiness extends AdapterBasicBusiness<FacturaSimulacionConceptoBIDTO, FacturaSimulacionConceptoBIMapper>
        implements IFacturaSimulacionConceptoBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 5034525914038331132L;

    @Override
    @Autowired(required = true)
    public void setDao(FacturaSimulacionConceptoBIMapper facturaSimulacionConceptoBIDO) {
        super.setDao(facturaSimulacionConceptoBIDO);
    }

    @Override
    public void init() {
    }

    @Override
    protected void beforeDelete(FacturaSimulacionConceptoBIDTO dto) throws RuleException, BusinessException, ApiException {
        super.beforeDelete(dto);

        if (dto.getFactura() == null && dto.getFactura().getId() != null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto.id de entrada - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public int deleteAll() throws BusinessException {
        try {
            return getDao().deleteAll();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }
}