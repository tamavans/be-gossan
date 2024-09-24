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

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.BEURI;
import es.gossan.kernel.system.communication.mail.business.IMailBusiness;
import es.gossan.kernel.system.communication.mail.exception.MailGosException;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_MAIL)
public class ControllerMAIL {

    private static final Logger logger = LoggerFactory.getLogger(ControllerMAIL.class);

    @Autowired
    private IMailBusiness mailBusiness;

    @PostMapping(path = "/enviar")
    public void enviar(@RequestBody MailDTO dto) {
        try {
            mailBusiness.config();
            mailBusiness.sendMail(dto);
        } catch (MailGosException ex) {
            logger.error(ex.getMessage(), ex);
            throw new UnprocessableEntity(ex.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }

    @PostMapping(path = "/enviar/{codCliente}")
    public void enviarCliente(@PathVariable(required = true) Long codCliente, @RequestBody MailDTO dto) {
        try {
            mailBusiness.config(codCliente);
            mailBusiness.sendMail(dto);
        } catch (MailGosException ex) {
            logger.error(ex.getMessage(), ex);
            throw new UnprocessableEntity(ex.getMessage());
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
