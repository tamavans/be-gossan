package es.gossan.be.system.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.app.cc.sms.SMSDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.communication.sms.business.ISMSFacade;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_SMS)
public class ControllerSMS {

    private static final Logger logger = LoggerFactory.getLogger(ControllerSMS.class);

    @Autowired
    private ISMSFacade smsFacade;
    @Autowired
    private IUtilsMessages utilsMessages;

    @PostMapping(path = "/enviar")
    public void enviar(@RequestBody SMSDTO smsdto) {
        try {
            smsFacade.enviarSMS(smsdto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @GetMapping(path = "/consultar")
    public SMSDTO consulta() {
        try {
            return smsFacade.consultaCreditos();
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
