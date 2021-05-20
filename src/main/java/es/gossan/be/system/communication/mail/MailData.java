package es.gossan.be.system.communication.mail;

import java.io.Serializable;
import java.util.List;

import es.gossan.common.dto.mail.AttachementDTO;

public class MailData implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = -7160771958727886353L;

    private String subject;
    private String template;
    private String from;
    private String fromName;
    private String reply;
    private String replyName;

    private List<AttachementDTO> attachements;
    private List<String> receiverMails;

    MailData(String subject, String template, String from, String fromName, String reply, String replyName, List<String> receiverMails,
            List<AttachementDTO> attachements) {
        super();
        this.subject = subject;
        this.template = template;
        this.from = from;
        this.fromName = fromName;
        this.reply = reply;
        this.replyName = replyName;
        this.receiverMails = receiverMails;
        this.attachements = attachements;
    }

    public List<AttachementDTO> getAttachements() {
        return attachements;
    }

    public List<String> getReceiverMails() {
        return receiverMails;
    }

    public void setReceiverMails(List<String> receiverMails) {
        this.receiverMails = receiverMails;
    }

    public String getSubject() {
        return subject;
    }

    public String getTemplate() {
        return template;
    }

    public String getFrom() {
        return from;
    }

    public String getFromName() {
        return fromName;
    }

    public String getReply() {
        return reply;
    }

    public String getReplyName() {
        return replyName;
    }

}
