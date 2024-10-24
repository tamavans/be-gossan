package es.gossan.be.core.exceptions;

public class UnprocessableEntity extends RuntimeException {

    private static final long serialVersionUID = 1927017506657344809L;

    private final String code;
    private final String type;

    public UnprocessableEntity(String message) {
        super(message);

        code = null;
        type = null;
    }

    public UnprocessableEntity(String message, Throwable cause) {
        super(message, cause);

        code = null;
        type = null;
    }

    public UnprocessableEntity(String message, String code, String type, Throwable cause) {
        super(message, cause);

        this.code = code;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getType() {
        return type;
    }
}
