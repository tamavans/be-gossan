package es.gossan.be.app.ge.direccion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.direccion.mapper.TipoDireccionCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.direccion.TipoDireccionCCDTO;

@Component("tipoDireccionCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoDireccionCCBusiness extends AdapterBasicBusiness<TipoDireccionCCDTO, TipoDireccionCCMapper> implements ITipoDireccionCCBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = -270512408162009728L;

    @Override
    @Autowired(required = true)
    public void setDao(TipoDireccionCCMapper tipoDireccionCCDAO) {
        super.setDao(tipoDireccionCCDAO);
    }

    @Override
    public void init() {
    }
}