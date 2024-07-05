package es.gossan.be.app.co.cobros.business;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.app.co.cobros.mapper.ConceptosCOMapper;
import es.gossan.kernel.core.AdapterBasicBusiness;
import es.gossan.kernel.core.exceptions.BusinessInternalException;
import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;

@Component("conceptosCOBusiness")
@RequestScope
@Transactional(rollbackFor = BusinessInternalException.class, propagation = Propagation.REQUIRED)
public class ConceptosCOBusiness extends AdapterBasicBusiness<ConceptosCODTO, ConceptosCOMapper> implements IConceptosCOBusiness {

    private static final long serialVersionUID = -1200498578150095412L;

    @Override
    @Autowired(required = true)
    public void setDao(ConceptosCOMapper conceptosCODAO) {
        super.setDao(conceptosCODAO);
    }

    @Override
    public void init() {
    }

}