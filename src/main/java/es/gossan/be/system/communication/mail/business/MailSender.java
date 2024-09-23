package es.gossan.be.system.communication.mail.business;

import java.net.ConnectException;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.spring.VelocityEngineUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.mail.javamail.MimeMessagePreparator;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;
import jakarta.mail.internet.MimeMessage;

public class MailSender implements IMailSender {

    private static final Logger logger = LoggerFactory.getLogger(MailSender.class);

    private transient VelocityEngine velocityEngine;
    private JavaMailSender clienteMailSender;
    private String fromMail;
    private String fromMailName;
    private String reply;

    public MailSender(VelocityEngine velocityEngine, JavaMailSender clienteMailSender, String fromMail, String fromMailName, String reply) {
        this.velocityEngine = velocityEngine;
        this.clienteMailSender = clienteMailSender;
        this.fromMail = fromMail;
        this.fromMailName = fromMailName;
        this.reply = reply;
    }

    @Override
    public void sendMail(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailGosException {
        if (dto == null || StringUtils.isEmpty(dto.getTemplate())) {
            throw new MailGosException("Faltan parámetros");
        }
        try {
            if ((dto.getMails() != null && !dto.getMails().isEmpty()) || (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                    || (dto.getCcmails() != null && !dto.getCcmails().isEmpty())) {
                MimeMessagePreparator preparator = new MimeMessagePreparator() {
                    public void prepare(MimeMessage mimeMessage) throws Exception {
                        Map<String, Object> model = new HashMap<String, Object>();
                        MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, "UTF-8");

                        message.setSubject(dto.getSubject());
                        if (StringUtils.isBlank(dto.getFrom())) {
                            if (StringUtils.isBlank(fromMailName)) {
                                message.setFrom(fromMail);
                            } else {
                                message.setFrom(fromMail, fromMailName);
                            }
                        } else {
                            if (!StringUtils.isBlank(dto.getFromName())) {
                                message.setFrom(dto.getFrom(), dto.getFromName());
                            } else {
                                message.setFrom(dto.getFrom());
                            }
                        }

                        if (StringUtils.isBlank(dto.getReply())) {
                            message.setReplyTo(reply);
                        } else {
                            if (!StringUtils.isBlank(dto.getReplyName())) {
                                message.setFrom(dto.getReply(), dto.getReplyName());
                            } else {
                                message.setFrom(dto.getReply());
                            }
                        }

                        if (attachements != null) {
                            for (AttachementDTO item : attachements) {
                                if (!StringUtils.isBlank(item.getName()) && item.getData() != null) {
                                    // if (item.getStream().markSupported()) {
                                    // item.getStream().reset();
                                    // }
                                    message.addAttachment(item.getName(), new ByteArrayResource(item.getData()));
                                }
                            }
                        }

                        // Informamos los destinatarios
                        if (dto.getMails() != null && !dto.getMails().isEmpty())
                            message.setTo(dto.getMails().toArray(new String[dto.getMails().size()]));
                        if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                            message.setCc(dto.getCcmails().toArray(new String[dto.getCcmails().size()]));
                        if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                            message.setBcc(dto.getBccmails().toArray(new String[dto.getBccmails().size()]));

                        if (params != null) {
                            // Informamos los parametros
                            for (String key : params.keySet()) {
                                model.put(key, params.get(key));
                            }
                        }

                        // Generar el correo a partir de la plantilla.
                        String text = VelocityEngineUtils.mergeTemplateIntoString(velocityEngine, dto.getTemplate(), "UTF-8", model);
                        message.setText(text, true);
                    }
                };
                logger.debug("Enviando mail...");
                try {
                    this.clienteMailSender.send(preparator);
                    if (dto.getMails() != null && !dto.getMails().isEmpty())
                        logger.debug("Mail enviado: " + dto.getMails().toString());
                    if (dto.getCcmails() != null && !dto.getCcmails().isEmpty())
                        logger.debug("Mail CC enviado: " + dto.getCcmails().toString());
                    if (dto.getBccmails() != null && !dto.getBccmails().isEmpty())
                        logger.debug("Mail BCC enviado: " + dto.getBccmails().toString());
                } catch (MailException me) {
                    if (me.getRootCause() instanceof ConnectException) {
                        logger.info("reintento de envio...");
                        clienteMailSender.send(preparator);
                        logger.debug("Mail enviado: " + dto.getMails().toString());
                    } else {
                        throw me;
                    }
                }
            }
        } catch (Throwable ex) {
            throw new MailGosException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

}
