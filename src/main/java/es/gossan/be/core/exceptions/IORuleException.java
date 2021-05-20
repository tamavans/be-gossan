package es.gossan.be.core.exceptions;

public class IORuleException extends java.io.IOException {

    /**
     * 
     */
    private static final long serialVersionUID = -4204443599924717778L;

    public IORuleException(String body) {
        super(body);
    }
}
