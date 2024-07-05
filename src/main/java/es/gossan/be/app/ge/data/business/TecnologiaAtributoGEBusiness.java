package es.gossan.be.app.ge.data.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.ge.data.mapper.TecnologiaAtributoGEMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.ge.TecnologiaAtributoGEDTO;

@Component("tecnologiaAtributoGEBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class TecnologiaAtributoGEBusiness extends AdapterBasicBusiness<TecnologiaAtributoGEDTO, TecnologiaAtributoGEMapper>
        implements ITecnologiaAtributoGEBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -1093930003196119517L;

    @Override
    @Autowired(required = true)
    public void setDao(TecnologiaAtributoGEMapper tecnologiaAtributoGEDAO) {
        super.setDao(tecnologiaAtributoGEDAO);
    }

    @Override
    public void init() {
    }
}