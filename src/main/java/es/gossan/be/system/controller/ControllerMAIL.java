package es.gossan.be.system.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_MAIL)
public class ControllerMAIL {

    private static final Logger logger = Logger.getLogger(ControllerMAIL.class);

    @Autowired
    private IClienteMailBusiness clienteMailBusiness;

    @PostMapping(path = "/enviar")
    public void enviar(@RequestBody MailDTO dto) {
        try {
            clienteMailBusiness.sendMail(dto);
        } catch (MailGosException ex) {
            logger.error(ex.getMessage(), ex);
            throw new UnprocessableEntity(ex.getMessage());
        }
    }
}
