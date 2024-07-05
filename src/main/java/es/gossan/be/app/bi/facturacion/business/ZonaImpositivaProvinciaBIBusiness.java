package es.gossan.be.app.bi.facturacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.bi.facturacion.mapper.ZonaImpositivaProvinciaBIMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.bi.facturacion.ZonaImpositivaProvinciaBIDTO;

@Component("zonaImpositivaProvinciaBIBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ZonaImpositivaProvinciaBIBusiness extends AdapterBasicBusiness<ZonaImpositivaProvinciaBIDTO, ZonaImpositivaProvinciaBIMapper>
        implements IZonaImpositivaProvinciaBIBusiness {
    /**
     * 
     */
    private static final long serialVersionUID = 7358646363450567754L;

    @Override
    @Autowired(required = true)
    public void setDao(ZonaImpositivaProvinciaBIMapper zonaImpositivaProvinciaBIDAO) {
        super.setDao(zonaImpositivaProvinciaBIDAO);
    }

    @Override
    public void init() {
    }
}