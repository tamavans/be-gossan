package es.gossan.be.app.ge.direccion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.TipoCalleCCMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.direccion.TipoCalleCCDTO;

@Component("tipoCalleCCBusiness")
@RequestScope
@Transactional(value = "#{txManager}", rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoCalleCCBusiness extends AdapterBasicBusiness<TipoCalleCCDTO, TipoCalleCCMapper> implements ITipoCalleCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -1050030531779073019L;

    @Override
    @Autowired(required = true)
    public void setDao(TipoCalleCCMapper tipoCalleCCDAO) {
        super.setDao(tipoCalleCCDAO);
    }

    @Override
    public void init() {
    }
}