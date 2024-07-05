package es.gossan.be.app.cc.abonados.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.cc.abonados.mapper.AbonadoObsCCMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.cc.abonados.AbonadoObsCCDTO;

@Component("abonadoObsCCBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class AbonadoObsCCBusiness extends AdapterBasicBusiness<AbonadoObsCCDTO, AbonadoObsCCMapper> implements IAbonadoObsCCBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 1396008535748717479L;

    @Override
    @Autowired(required = true)
    public void setDao(AbonadoObsCCMapper abonadoObsCCDAO) {
        super.setDao(abonadoObsCCDAO);
    }

    @Override
    public void init() {
    }
}