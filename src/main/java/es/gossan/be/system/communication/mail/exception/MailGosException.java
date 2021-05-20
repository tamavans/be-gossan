package es.gossan.be.system.communication.mail.exception;

public class MailGosException extends Exception {

    /**
     * 
     */
    private static final long serialVersionUID = -8648640274681887280L;

    public MailGosException(String cause, Throwable throwable) {
        super(cause, throwable);
    }

    public MailGosException(String cause) {
        super(cause);
    }

}
