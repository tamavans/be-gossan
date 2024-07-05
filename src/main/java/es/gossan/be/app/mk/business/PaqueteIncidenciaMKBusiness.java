package es.gossan.be.app.mk.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.mk.mapper.PaqueteIncidenciaMKMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.mk.comercial.PaqueteIncidenciaMKDTO;

@Component("paqueteIncidenciaMKBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class PaqueteIncidenciaMKBusiness extends AdapterBasicBusiness<PaqueteIncidenciaMKDTO, PaqueteIncidenciaMKMapper>
        implements IPaqueteIncidenciaMKBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -5765916701715173306L;

    @Override
    @Autowired(required = true)
    public void setDao(PaqueteIncidenciaMKMapper paqueteIncidenciaMKDAO) {
        super.setDao(paqueteIncidenciaMKDAO);
    }

    @Override
    public void init() {
    }
}