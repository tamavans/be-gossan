package es.gossan.be.app.sp.incidencias.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.incidencias.mapper.SubIncidenciaSPMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.sp.incidencias.SubIncidenciaSPDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
@Component("subIncidenciaSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SubIncidenciaSPBusiness extends AdapterBasicBusiness<SubIncidenciaSPDTO, SubIncidenciaSPMapper> implements ISubIncidenciaSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -8508291810411179201L;

    @Override
    @Autowired(required = true)
    public void setDao(SubIncidenciaSPMapper subIncidenciaSPDAO) {
        super.setDao(subIncidenciaSPDAO);
    }

    @Override
    public void init() {
    }

}