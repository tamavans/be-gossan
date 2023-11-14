package es.gossan.be.core.exceptions;

import es.gossan.be.error.management.ClassIdEnum;
import es.gossan.be.error.management.ErrorManagement;
import es.gossan.be.error.management.IClassErrorEnum;

public class ApiException extends BusinessInternalException {

    private static final long serialVersionUID = 2879356353177806124L;

    private final String code;

    public ApiException(String message, Throwable throwable) {
        super(message, throwable);

        code = null;
    }

    public ApiException(String message) {
        super(message);

        code = null;
    }

    public ApiException(String message, String code) {
        super(message);
        this.code = code;
    }

    public ApiException(ClassIdEnum classId, IClassErrorEnum classError) {
        super(ErrorManagement.exceptionMessage(classError));
        this.code = ErrorManagement.exceptionCode(classId, classError);
    }

    public ApiException(ClassIdEnum classId, IClassErrorEnum classError, String field) {
        super(ErrorManagement.exceptionMessage(classError, field));
        this.code = ErrorManagement.exceptionCode(classId, classError);
    }

    public ApiException(ClassIdEnum classId, IClassErrorEnum classError, String field, Object value) {
        super(ErrorManagement.exceptionMessage(classError, field, value.toString()));
        this.code = ErrorManagement.exceptionCode(classId, classError);
    }

    public String getCode() {
        return code;
    }
}