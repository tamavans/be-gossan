package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.sepa.business.IGenDebitoBusiness;
import es.gossan.common.dto.app.co.cobros.GenDebitoDTO;

@RestController
@Scope("prototype")
@RequestMapping("/app/co/remesas")
public class ControllerCORemesas {

    private static Logger logger = LoggerFactory.getLogger(ControllerCORemesas.class);

    @Autowired
    private IGenDebitoBusiness genDebitoBusiness;
    @Autowired
    private IGenDebitoBusiness genDebitoStripeBusiness;

    @PostMapping(path = "/generar-sepa")
    public void generarSepa(@RequestBody GenDebitoDTO dto) {
        try {
            genDebitoBusiness.doRemesa(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/generar-stripe")
    public void generarStripe(@RequestBody GenDebitoDTO dto) {
        try {
            genDebitoStripeBusiness.doRemesa(dto);
        } catch (RuleException re) {
            throw new UnprocessableEntity(re.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
