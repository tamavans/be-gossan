package es.gossan.be.app.ra.llamadas.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.llamadas.mapper.TipLlamadaRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.llamadas.TipLlamadaRADTO;

@Component("tipLlamadaRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipLlamadaRABusiness extends AdapterBasicBusiness<TipLlamadaRADTO, TipLlamadaRAMapper> implements ITipLlamadaRABusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4356402171650719289L;

    @Override
    @Autowired(required = true)
    public void setDao(TipLlamadaRAMapper tipLlamadaRADAO) {
        super.setDao(tipLlamadaRADAO);
    }

    @Override
    public void init() {
    }
}