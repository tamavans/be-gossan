package es.gossan.be.system.communication.mail.business;

import java.util.List;
import java.util.Map;

import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.mail.AttachementDTO;

public interface IMailBusiness {

    public void sendMail(final String template, final String mailFrom, final String subject, final List<String> mail, final Map<String, ?> params,
            final AttachementDTO... attachements) throws MailGosException;

    public void sendMail(String template, String subject, List<String> mail, Map<String, ?> params, AttachementDTO... attachements)
            throws MailGosException;

}
