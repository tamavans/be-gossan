package es.gossan.be.core.exceptions;

public class RuleException extends BusinessInternalException {

    /**
     * 
     */
    private static final long serialVersionUID = 8693805011577139041L;

    /**
     * @param message
     * @param throwable
     */
    public RuleException(String message, Throwable throwable) {
        super(message, throwable);
    }

    /**
     * 
     * @param message
     */
    public RuleException(String message) {
        super(message);
    }
}