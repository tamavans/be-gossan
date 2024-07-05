package es.gossan.be.app.pr.business;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.pr.mapper.ConceptosAteneaPRMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.pr.ConceptoAteneaPRDTO;

@Component("conceptosAteneaPRBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ConceptosAteneaPRBusiness extends AdapterBasicBusiness<ConceptoAteneaPRDTO, ConceptosAteneaPRMapper>
        implements IConceptosAteneaPRBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -4095310134807839554L;

    @Override
    public void init() {
    }

}