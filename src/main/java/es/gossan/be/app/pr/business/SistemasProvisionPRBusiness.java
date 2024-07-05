package es.gossan.be.app.pr.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.SistemasProvisionPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.pr.aeat.SistemasProvisionPRDTO;

@Component("sistemasProvisionPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class SistemasProvisionPRBusiness extends AdapterBasicBusiness<SistemasProvisionPRDTO, SistemasProvisionPRMapper>
        implements ISistemasProvisionPRBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 1341993098119659569L;

    @Override
    @Autowired(required = true)
    public void setDao(SistemasProvisionPRMapper sistemasProvisionPRDAO) {
        super.setDao(sistemasProvisionPRDAO);
    }

    @Override
    public void init() {
    }

}