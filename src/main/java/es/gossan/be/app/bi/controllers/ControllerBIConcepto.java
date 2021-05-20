package es.gossan.be.app.bi.controllers;

import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.bi.facturacion.business.IConceptosBIBusiness;
import es.gossan.be.app.bi.facturacion.mapper.ConceptosBIMapper;
import es.gossan.be.core.BasicController;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.app.bi.facturacion.ConceptosBIDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.BI.CONTROLLER_BI_CONCEPTO)
public class ControllerBIConcepto extends BasicController<ConceptosBIDTO, ConceptosBIMapper, IConceptosBIBusiness> {

    private static Logger logger = Logger.getLogger(ControllerBIConcepto.class);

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

    @RequestMapping(path = "/getComboConceptos", method = RequestMethod.GET)
    public List<ConceptosBIDTO> getComboConceptos() {
        try {
            return getBusiness().getComboConceptos();
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerCtaContables", method = RequestMethod.GET)
    public List<Long> obtenerCtaContables() {
        try {
            return getBusiness().obtenerCtaContables(new ConceptosBIDTO());
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }

    @RequestMapping(path = "/obtenerConceptosPorTipo/{tipoConcepto}", method = RequestMethod.GET)
    public List<ConceptosBIDTO> obtenerConceptosPorTipo(@PathVariable long tipoConcepto) {
        try {
            ConceptosBIDTO c = new ConceptosBIDTO();
            c.setTipConcepto(tipoConcepto);
            return getBusiness().obtenerConceptosPorTipo(c);
        } catch (BusinessException ex) {
            logger.error(ex.getMessage(), ex);
            throw new InternalErrorException();
        }
    }
}
