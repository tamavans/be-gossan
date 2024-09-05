package es.gossan.be.app.co.cobros.controllers;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.co.cobros.ConceptosCODTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.app.co.cobros.business.IConceptosCOBusiness;
import es.gossan.kernel.app.co.cobros.mapper.ConceptosCOMapper;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_CONCEPTO)
public class ControllerCOConcepto extends BasicController<ConceptosCODTO, ConceptosCOMapper, IConceptosCOBusiness> {

    private static Logger logger = Logger.getLogger(ControllerCOConcepto.class);

    @Override
    @Autowired
    public void setBusiness(IConceptosCOBusiness conceptosCOBusiness) {
        super.setBusiness(conceptosCOBusiness);
    }

    @Override
    protected ConceptosCODTO getObjectFor(Long id) {
        return new ConceptosCODTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

}
