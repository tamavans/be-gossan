package es.gossan.be.system.controller;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.gossan.be.app.cc.clientes.business.IClienteCCBusiness;
import es.gossan.be.core.exceptions.BusinessException;
import es.gossan.be.core.exceptions.RuleException;
import es.gossan.be.core.exceptions.UnprocessableEntity;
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

    private static final Logger logger = Logger.getLogger(ControllerMAIL.class);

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

    @PostMapping(path = "/enviar/{codcliente}")
    public void enviarCliente(
            @PathVariable(required = true, value = "Código de cliente a través del cual se obtendrá la configuración de envío") Long codCliente,
            @RequestBody MailDTO dto) {
        try {
            if (codCliente != null) {
                ConfigMailDTO configMail = configMailBusiness.ofCliente(clienteCCBusiness.findById(new ClienteCCDTO(codCliente)));

                if (configMail != null) {
                    clienteMailBusiness.inicializarJavaMail(configMail.getConfig(), configMail.getProperties());
                }
            }

            clienteMailBusiness.sendMail(dto);
        } catch (MailGosException | BusinessException | RuleException ex) {
            logger.error(ex.getMessage(), ex);
            throw new UnprocessableEntity(ex.getMessage());
        }
    }
}
