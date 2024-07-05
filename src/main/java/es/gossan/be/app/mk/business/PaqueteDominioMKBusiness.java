package es.gossan.be.app.mk.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PaqueteDominioMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.mk.comercial.PaqueteDominioMKDTO;

@Component("paqueteDominioMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteDominioMKBusiness extends AdapterBasicBusiness<PaqueteDominioMKDTO, PaqueteDominioMKMapper> implements IPaqueteDominioMKBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -789706639373916600L;

    @Override
    @Autowired(required = true)
    public void setDao(PaqueteDominioMKMapper paqueteDominioMKDAO) {
        super.setDao(paqueteDominioMKDAO);
    }

    @Override
    public void init() {
    }
}