package es.gossan.be.core.exceptions;

public class BonoSocialException extends BusinessException {

    private static final long serialVersionUID = 2472899601965953664L;

    public BonoSocialException(String message) {
        super(message, message);
    }
}
