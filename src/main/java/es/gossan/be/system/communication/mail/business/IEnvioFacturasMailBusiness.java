package es.gossan.be.system.communication.mail.business;

import java.util.Map;

import org.springframework.mail.javamail.JavaMailSender;

import es.gossan.be.system.communication.mail.MailData;
import es.gossan.be.system.communication.mail.exception.MailGosException;

public interface IEnvioFacturasMailBusiness {

    public static final String TEMPLATE_MAIL_ENVIO_FACTURA = "envio_factura_generico.vm";

    void enviarMail(JavaMailSender mailSender, MailData mailData, final Map<String, Object> model) throws MailGosException;
}