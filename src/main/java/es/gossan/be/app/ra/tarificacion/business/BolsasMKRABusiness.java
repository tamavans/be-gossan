package es.gossan.be.app.ra.tarificacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.BolsasMKRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.tarificacion.BolsasMKRADTO;

@Component("bolsasMKRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class BolsasMKRABusiness extends AdapterBasicBusiness<BolsasMKRADTO, BolsasMKRAMapper> implements IBolsasMKRABusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 7844608810788936278L;

    @Override
    @Autowired(required = true)
    public void setDao(BolsasMKRAMapper bolsasMKRADAO) {
        super.setDao(bolsasMKRADAO);
    }

    @Override
    public void init() {
    }
}