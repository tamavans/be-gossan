package es.gossan.be.system.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.BasicController;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.core.utils.IUtilsMessages;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_MAIL)
public class ControllerMAIL {

    private static final Logger logger = LoggerFactory.getLogger(ControllerMAIL.class);

    @Autowired
    private IMailBusiness mailBusiness;
    @Autowired
    private IUtilsMessages utilsMessages;

    @PostMapping(path = "/enviar")
    public void enviar(@RequestBody MailDTO dto) {
        try {
            mailBusiness.configFromGsParam();
            mailBusiness.sendMail(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }

    @PostMapping(path = "/enviar/{codCliente}")
    public void enviarCliente(@PathVariable(required = true) Long codCliente, @RequestBody MailDTO dto) {
        try {
            mailBusiness.configFromCliente(codCliente);
            mailBusiness.sendMail(dto);
        } catch (Exception e) {
            BasicController.managerException(e, logger, utilsMessages);

            throw new IllegalStateException();
        }
    }
}
