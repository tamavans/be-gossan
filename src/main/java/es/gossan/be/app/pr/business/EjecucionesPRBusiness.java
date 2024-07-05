package es.gossan.be.app.pr.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.EjecucionesPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.pr.EjecucionesPRDTO;

@Component("ejecucionesPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EjecucionesPRBusiness extends AdapterBasicBusiness<EjecucionesPRDTO, EjecucionesPRMapper> implements IEjecucionesPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4095310134807839554L;

    @Override
    @Autowired(required = true)
    public void setDao(EjecucionesPRMapper ejecucionesPRDAO) {
        super.setDao(ejecucionesPRDAO);
    }

    @Override
    public void init() {
    }
}