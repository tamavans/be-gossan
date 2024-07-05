package es.gossan.be.app.ra.tarificacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.FracSegundoRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.tarificacion.FracSegundoRADTO;

@Component("fracSegundoRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class FracSegundoRABusiness extends AdapterBasicBusiness<FracSegundoRADTO, FracSegundoRAMapper> implements IFracSegundoRABusiness {
    /**
     * serrial uid
     */
    private static final long serialVersionUID = 1873159578160595478L;

    @Override
    @Autowired(required = true)
    public void setDao(FracSegundoRAMapper fracSegundoRADAO) {
        super.setDao(fracSegundoRADAO);
    }

    @Override
    public void init() {
    }
}