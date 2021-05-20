package es.gossan.be.app.bi.facturacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.EmpresaBIMapper;
import es.gossan.be.core.AdapterBasicBusiness;
import es.gossan.be.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.bi.facturacion.EmpresaBIDTO;

@Component("empresaBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class EmpresaBIBusiness extends AdapterBasicBusiness<EmpresaBIDTO, EmpresaBIMapper> implements IEmpresaBIBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6369479330993314307L;

    @Override
    public void init() {
    }

    @Override
    @Autowired(required = true)
    public void setDao(EmpresaBIMapper empresaBIDAO) {
        super.setDao(empresaBIDAO);
    }
}
