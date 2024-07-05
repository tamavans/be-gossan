package es.gossan.be.app.ge.data.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.data.mapper.TipoImpresionGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.TipoImpresionGEDTO;

@Component("tipoImpresionGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TipoImpresionGEBusiness extends AdapterBasicBusiness<TipoImpresionGEDTO, TipoImpresionGEMapper> implements ITipoImpresionGEBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -7919005218290240915L;

    @Override
    @Autowired(required = true)
    public void setDao(TipoImpresionGEMapper tipoImpresionGEDAO) {
        super.setDao(tipoImpresionGEDAO);
    }

    @Override
    public void init() {
    }
}