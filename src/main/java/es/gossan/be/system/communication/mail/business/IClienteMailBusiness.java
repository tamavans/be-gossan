package es.gossan.be.system.communication.mail.business;

import java.util.Map;
import java.util.Properties;

import es.gossan.be.system.communication.mail.exception.MailGosException;
import es.gossan.common.dto.mail.AttachementDTO;
import es.gossan.common.dto.mail.MailDTO;

public interface IClienteMailBusiness {

    IMailSender externalMail();

    void inicializarJavaMail(Map<String, String> configMail, Properties javaMailProperties);

    void enviarAlarmas(final MailDTO dto, final Map<String, ?> params) throws MailGosException;

    void sendMail(final MailDTO dto, final Map<String, ?> params, final AttachementDTO... attachements) throws MailGosException;

    void sendMail(final MailDTO dto, final Map<String, ?> params, final String fname, final String frommail, final AttachementDTO... attachements)
            throws MailGosException;

    void sendMail(MailDTO dto) throws MailGosException;

}
