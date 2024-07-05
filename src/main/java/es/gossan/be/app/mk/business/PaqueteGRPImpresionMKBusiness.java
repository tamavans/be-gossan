package es.gossan.be.app.mk.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PaqueteGRPImpresionMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessException;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.mk.comercial.PaqueteGRPImpresionMKDTO;

@Component("paqueteGRPImpresionMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteGRPImpresionMKBusiness extends AdapterBasicBusiness<PaqueteGRPImpresionMKDTO, PaqueteGRPImpresionMKMapper>
        implements IPaqueteGRPImpresionMKBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -797728797425852498L;

    @Override
    @Autowired(required = true)
    public void setDao(PaqueteGRPImpresionMKMapper paqueteGRPImpresionMKDAO) {
        super.setDao(paqueteGRPImpresionMKDAO);
    }

    @Override
    public void init() {

    }

    @Override
    public void deleteByPackage(PaqueteGRPImpresionMKDTO p) throws BusinessException {
        try {
            getDao().deleteByPackage(p);
        } catch (Exception ex) {
            throw new BusinessException(ex.getMessage(), ex);
        }
    }
}