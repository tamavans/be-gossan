package es.gossan.be.system.communication.mail.business;

import java.io.Serializable;
import java.net.ConnectException;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.spring.VelocityEngineUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import es.gossan.be.system.communication.mail.MailData;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.mail.AttachementDTO;
import jakarta.mail.internet.MimeMessage;

@Component("envioFacturasMailBusiness")
@RequestScope
public class EnvioFacturasMailBusiness implements Serializable, IEnvioFacturasMailBusiness {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 2330772698636287133L;

    private static final Logger logger = LoggerFactory.getLogger(ClienteMailBusiness.class);

    @Autowired(required = true)
    @Qualifier("velocityEngineExterno")
    private transient VelocityEngine velocityEngine;

    @Override
    public void enviarMail(JavaMailSender mailSender, MailData mailData, final Map<String, Object> model) throws MailGosException {

        validateMailData(mailSender, mailData);

        MimeMessagePreparator preparator = new MimeMessagePreparator() {
            public void prepare(MimeMessage mimeMessage) throws Exception {
                MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                message.setSubject(mailData.getSubject());

                if (!StringUtils.isBlank(mailData.getFromName())) {
                    message.setFrom(mailData.getFrom(), mailData.getFromName());

                } else {
                    message.setFrom(mailData.getFrom());
                }

                if (!StringUtils.isBlank(mailData.getReply())) {
                    if (!StringUtils.isBlank(mailData.getReplyName())) {
                        message.setReplyTo(mailData.getReply(), mailData.getReplyName());
                    } else {
                        message.setReplyTo(mailData.getReply());
                    }
                }

                if (mailData.getAttachements() != null) {
                    for (AttachementDTO attach : mailData.getAttachements()) {
                        if (!StringUtils.isBlank(attach.getName()) && attach.getData() != null) {
                            message.addAttachment(attach.getName(), new ByteArrayResource(attach.getData()));
                        }
                    }
                }

                // Informamos los destinatarios
                message.setTo(mailData.getReceiverMails().toArray(new String[mailData.getReceiverMails().size()]));

                // Generar el correo a partir de la plantilla.
                String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, mailData.getTemplate(), "UTF-8", model);
                message.setText(text, true);
            }
        };

        logger.debug("Enviando mail...");
        try {
            mailSender.send(preparator);
            logger.debug("Mail enviado: " + mailData.getReceiverMails().toString());
        } catch (MailException me) {
            if (me.getRootCause() instanceof ConnectException) {
                logger.info("reintento de envio...");
                mailSender.send(preparator);
                logger.debug("Mail enviado: " + mailData.getReceiverMails().toString());
            } else {
                throw new MailGosException(me.getMessage(), me);
            }
        } catch (Throwable me) {
            throw new MailGosException(me.getMessage(), me);
        }

    }

    private void validateMailData(JavaMailSender mailSender, MailData mailData) throws MailGosException {
        if (mailSender == null || mailData == null

                || mailData.getReceiverMails() == null || mailData.getReceiverMails().isEmpty()

                || StringUtils.isEmpty(mailData.getTemplate())

                || StringUtils.isBlank(mailData.getFrom())) {
            throw new MailGosException("Faltan parámetros");
        }
    }

    /**
     * @return the velocityEngine
     */
    public VelocityEngine getVelocityEngine() {
        return velocityEngine;
    }

    /**
     * @param velocityEngine
     *            the velocityEngine to set
     */
    public void setVelocityEngine(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
    }
}
