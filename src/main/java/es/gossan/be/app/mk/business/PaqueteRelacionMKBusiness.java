package es.gossan.be.app.mk.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PaqueteRelacionMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.mk.comercial.PaqueteRelacionMKDTO;

@Component("paqueteRelacionMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteRelacionMKBusiness extends AdapterBasicBusiness<PaqueteRelacionMKDTO, PaqueteRelacionMKMapper>
        implements IPaqueteRelacionMKBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -4056055677935728854L;

    @Override
    @Autowired(required = true)
    public void setDao(PaqueteRelacionMKMapper paqueteRelacionMKDAO) {
        super.setDao(paqueteRelacionMKDAO);
    }

    @Override
    public void init() {
    }

}