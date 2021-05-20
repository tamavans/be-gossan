package es.gossan.be.core.exceptions;

/**
 * 
 * @author jmsanchez
 *
 */
public class BusinessException extends BusinessInternalException {

    /**
     * 
     */
    private static final long serialVersionUID = -5549883214061244281L;

    /**
     * @param cause
     *            indica la causa del error (será un dato interno).
     * @param message
     *            mensaje al usuario.
     */
    public BusinessException(String message, String cause) {
        this(message, new Exception(cause));
    }

    public BusinessException(String cause, Throwable throwable) {
        super(cause, throwable);
    }

}