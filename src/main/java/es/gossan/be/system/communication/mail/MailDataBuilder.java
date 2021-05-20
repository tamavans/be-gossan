package es.gossan.be.system.communication.mail;

import java.util.List;

import es.gossan.common.dto.mail.AttachementDTO;

public class MailDataBuilder {

    private String subject;
    private String template;
    private String from;
    private String fromName;
    private String reply;
    private String replyName;

    private List<AttachementDTO> attachements;
    private List<String> receiverMails;

    public MailDataBuilder() {
    }

    public MailDataBuilder subject(String subject) {
        this.subject = subject;
        return this;
    }

    public MailDataBuilder template(String template) {
        this.template = template;
        return this;
    }

    public MailDataBuilder from(String from) {
        this.from = from;
        return this;
    }

    public MailDataBuilder fromName(String fromName) {
        this.fromName = fromName;
        return this;
    }

    public MailDataBuilder reply(String reply) {
        this.reply = reply;
        return this;
    }

    public MailDataBuilder replyName(String replyName) {
        this.replyName = replyName;
        return this;
    }

    public MailDataBuilder receiverMails(List<String> receiverMails) {
        this.receiverMails = receiverMails;
        return this;
    }

    public MailDataBuilder attachements(List<AttachementDTO> attachements) {
        this.attachements = attachements;
        return this;
    }

    public MailData build() {
        return new MailData(subject, template, from, fromName, reply, replyName, receiverMails, attachements);
    }

}
