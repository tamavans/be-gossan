package es.gossan.be.app.co.cobros.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.kernel.sepa.business.IGenDebitoBusiness;
import es.gossan.common.dto.app.co.cobros.GenDebitoDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.CO.CONTROLLER_CO_REMESAS)
public class ControllerCORemesas {

    private static Logger logger = LoggerFactory.getLogger(ControllerCORemesas.class);

    @Autowired
    private IGenDebitoBusiness genDebitoBusiness;
    @Autowired
    private IGenDebitoBusiness genDebitoStripeBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping(path = "/generar-sepa")
    public void generarSepa(@RequestBody GenDebitoDTO dto) {
        try {
            genDebitoBusiness.doRemesa(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/generar-stripe")
    public void generarStripe(@RequestBody GenDebitoDTO dto) {
        try {
            genDebitoStripeBusiness.doRemesa(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
