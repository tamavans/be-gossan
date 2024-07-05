package es.gossan.be.app.it.seafile.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.it.seafile.mapper.ServicioSeafileMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.it.seafile.ServicioSeafileDTO;

@Component("servicioSeafileBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ServicioSeafileBusiness extends AdapterBasicBusiness<ServicioSeafileDTO, ServicioSeafileMapper> implements IServicioSeafileBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5094176203779377985L;

    @Override
    @Autowired(required = true)
    public void setDao(ServicioSeafileMapper servicioSeafileDAO) {
        super.setDao(servicioSeafileDAO);
    }

    @Override
    public void init() {
    }

}