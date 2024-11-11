package es.gossan.be.app.it.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.it.masmovil.business.IMasMovilBusiness;
import es.gossan.be.core.BasicController;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.IT.TELEFONIA_MASMOVIL)
public class ControllerITMasMovil {

    private static final Logger logger = LoggerFactory.getLogger(ControllerITMasMovil.class);

    @Autowired
    private IMasMovilBusiness masMovilBusiness;
    @Autowired
    protected IUtilsMessages utilsMessages;

    @PostMapping(path = "/post-alta-movil")
    public void procesarAltaNuevas() {
        try {
            masMovilBusiness.recuperarAltaNuevas();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/post-port-movil")
    public void procesarPortabilidades() {
        try {
            masMovilBusiness.procesarPortabilidades();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
