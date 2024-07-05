package es.gossan.be.app.cl.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cl.mapper.AccionAsignacionesCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.cc.callcenter.AccionAsignacionesCLDTO;

@Component("accionAsignacionesCLBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AccionAsignacionesCLBusiness extends AdapterBasicBusiness<AccionAsignacionesCLDTO, AccionAsignacionesCLMapper>
        implements IAccionAsignacionesCLBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7240931832498877079L;

    @Override
    @Autowired(required = true)
    public void setDao(AccionAsignacionesCLMapper accionAsignacionesCLDAO) {
        super.setDao(accionAsignacionesCLDAO);
    }

    @Override
    public void init() {
    }
}