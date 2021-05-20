package es.gossan.be.system.communication.mail.business;

import java.util.Map;

import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;

public interface IMailSender {
    void sendMail(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailGosException;
}
