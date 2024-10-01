package es.gossan.be.app.pr.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.app.pr.business.IConceptosAteneaPRBusiness;
import es.gossan.kernel.app.pr.mapper.ConceptosAteneaPRMapper;
import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.pr.ConceptoAteneaPRDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
@RequestMapping(BEURI.PR.CONTROLLER_PR_CONCEPTO_ATENEA)
public class ControllerPRConceptoAtenea extends BasicController<ConceptoAteneaPRDTO, ConceptosAteneaPRMapper, IConceptosAteneaPRBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerPRConceptoAtenea.class);

    @Override
    @Autowired
    public void setBusiness(IConceptosAteneaPRBusiness conceptosAteneaPRBusiness) {
        super.setBusiness(conceptosAteneaPRBusiness);
    }

    @Override
    protected ConceptoAteneaPRDTO getObjectFor(Long id) {
        return new ConceptoAteneaPRDTO();
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
