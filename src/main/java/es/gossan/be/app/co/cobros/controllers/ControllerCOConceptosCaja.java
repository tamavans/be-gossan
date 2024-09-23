package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cajas.ConceptosCajaCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cajas.business.IConceptosCajaCOBusiness;
import es.gossan.kernel.app.co.cajas.mapper.ConceptosCajaCOMapper;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore
@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CONCEPTOSCAJA)
public class ControllerCOConceptosCaja extends BasicController<ConceptosCajaCODTO, ConceptosCajaCOMapper, IConceptosCajaCOBusiness> {

    private static final Logger logger = LoggerFactory.getLogger(ControllerCOConceptosCaja.class);

    @Autowired
    @Override
    protected void setBusiness(IConceptosCajaCOBusiness conceptosCajaCOBusiness) {
        super.setBusiness(conceptosCajaCOBusiness);
    }

    @Override
    protected ConceptosCajaCODTO getObjectFor(Long id) {
        return new ConceptosCajaCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
