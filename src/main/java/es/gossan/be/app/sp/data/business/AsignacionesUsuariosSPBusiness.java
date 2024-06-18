package es.gossan.be.app.sp.data.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.sp.data.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.sp.incidencias.AsignacionesUsuariosSPDTO;

@Component("asignacionesUsuariosSPBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AsignacionesUsuariosSPBusiness extends AdapterBasicBusiness<AsignacionesUsuariosSPDTO, AsignacionesUsuariosSPMapper>
        implements IAsignacionesUsuariosSPBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4882090645169676686L;

    @Override
    @Autowired(required = true)
    public void setDao(AsignacionesUsuariosSPMapper asignacionesUsuariosSPDAO) {
        super.setDao(asignacionesUsuariosSPDAO);
    }

    @Override
    public void init() {
    }

}
