package es.gossan.be.system.controller;

import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.kernel.core.exceptions.ApiException;
import es.gossan.kernel.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.InternalErrorException;
import es.gossan.be.system.communication.mail.business.ConfigMailDTO;
import es.gossan.be.system.communication.mail.business.IClienteMailBusiness;
import es.gossan.be.system.communication.mail.business.IConfigMailBusiness;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.app.cc.clientes.ClienteCCDTO;
import es.gossan.common.dto.mail.MailDTO;
import es.gossan.common.utils.BEURI;

@RestController
@Scope("prototype")
@RequestMapping(BEURI.SYSTEM.CONTROLLER_MAIL)
public class ControllerMAIL {

    private static final Logger logger = LoggerFactory.getLogger(ControllerMAIL.class);

    @Autowired
    private IClienteMailBusiness clienteMailBusiness;
    @Autowired
    private IConfigMailBusiness configMailBusiness;
    @Autowired
    private IClienteCCBusiness clienteCCBusiness;

    @PostMapping(path = "/enviar")
    public void enviar(@RequestBody MailDTO dto) {
        try {
            clienteMailBusiness.sendMail(dto);
        } catch (MailGosException ex) {
            logger.error(ex.getMessage(), ex);
            throw new UnprocessableEntity(ex.getMessage());
        }
    }

    @PostMapping(path = "/enviar/{codCliente}")
    public void enviarCliente(@PathVariable(required = true) Long codCliente, @RequestBody MailDTO dto) {
        try {
            ConfigMailDTO configMail = configMailBusiness.ofCliente(clienteCCBusiness.findById(new ClienteCCDTO(codCliente)));

            if (configMail != null) {
                clienteMailBusiness.inicializarJavaMail(configMail.getConfig(), configMail.getProperties());
            }

            clienteMailBusiness.sendMail(dto);
        } catch (MailGosException | RuleException ex) {
            logger.error(ex.getMessage(), ex);
            throw new UnprocessableEntity(ex.getMessage());
        } catch (ApiException ae) {
            throw new UnprocessableEntity(ae.getMessage(), ae);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            throw new InternalErrorException();
        }
    }
}
