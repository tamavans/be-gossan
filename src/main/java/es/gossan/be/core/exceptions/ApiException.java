package es.gossan.be.core.exceptions;

public class ApiException extends BusinessInternalException {

    private static final long serialVersionUID = 2879356353177806124L;

    public ApiException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public ApiException(String message) {
        super(message);
    }
}