package es.gossan.be.app.mk.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PenalizacionesMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.mk.comercial.PenalizacionesMKDTO;

@Component("penalizacionesMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PenalizacionesMKBusiness extends AdapterBasicBusiness<PenalizacionesMKDTO, PenalizacionesMKMapper> implements IPenalizacionesMKBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 8087694060635378534L;

    @Override
    @Autowired(required = true)
    public void setDao(PenalizacionesMKMapper penalizacionesMKDAO) {
        super.setDao(penalizacionesMKDAO);
    }

    @Override
    public void init() {
    }
}