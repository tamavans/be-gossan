package es.gossan.be.app.ra.tarificacion.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ra.tarificacion.mapper.ClasTariOperRAMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ra.tarificacion.ClasTariOperRADTO;

@Component("clasTariOperRABusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ClasTariOperRABusiness extends AdapterBasicBusiness<ClasTariOperRADTO, ClasTariOperRAMapper> implements IClasTariOperRABusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 3037594204621289825L;

    @Override
    @Autowired(required = true)
    public void setDao(ClasTariOperRAMapper clasTariOperRADAO) {
        super.setDao(clasTariOperRADAO);
    }

    @Override
    public void init() {
    }
}