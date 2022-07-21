package es.gossan.be.core.exceptions;

public class UnprocessableEntity extends RuntimeException {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1927017506657344809L;

    public UnprocessableEntity(String message) {
        super(message);
    }

    public UnprocessableEntity(String message, Throwable cause) {
        super(message, cause);
    }
}
