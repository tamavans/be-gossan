package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.kernel.app.bi.facturacion.mapper.ConceptosBIMapper;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CONCEPTO)
public class ControllerBIConcepto extends BasicController<ConceptosBIDTO, ConceptosBIMapper, IConceptosBIBusiness> {

    private static Logger logger = LoggerFactory.getLogger(ControllerBIConcepto.class);

    @Override
    @Autowired
    public void setBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        super.setBusiness(conceptosBIBusiness);
    }

    @Override
    protected ConceptosBIDTO getObjectFor(Long id) {
        return new ConceptosBIDTO(id);
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @GetMapping(path = "/getComboConceptos")
    public List<ConceptosBIDTO> getComboConceptos() {
        try {
            return getBusiness().getComboConceptos();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerCtaContables")
    public List<Long> obtenerCtaContables() {
        try {
            return getBusiness().obtenerCtaContables(new ConceptosBIDTO());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @GetMapping(path = "/obtenerConceptosPorTipo/{tipoConcepto}")
    public List<ConceptosBIDTO> obtenerConceptosPorTipo(@PathVariable long tipoConcepto) {
        try {
            ConceptosBIDTO c = new ConceptosBIDTO();
            c.setTipConcepto(tipoConcepto);
            return getBusiness().obtenerConceptosPorTipo(c);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
