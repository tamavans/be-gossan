package es.gossan.be.app.cl.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cl.mapper.AsistenteAsignacionesCLMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.cc.callcenter.AsistenteAsignacionesCLDTO;

@Component("asistenteAsignacionesCLBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsistenteAsignacionesCLBusiness extends AdapterBasicBusiness<AsistenteAsignacionesCLDTO, AsistenteAsignacionesCLMapper>
        implements IAsistenteAsignacionesCLBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -6123186776731532515L;

    @Override
    @Autowired(required = true)
    public void setDao(AsistenteAsignacionesCLMapper asistenteAsignacionesCLDAO) {
        super.setDao(asistenteAsignacionesCLDAO);
    }

    @Override
    public void init() {
    }
}