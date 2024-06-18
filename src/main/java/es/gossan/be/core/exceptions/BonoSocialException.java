package es.gossan.be.core.exceptions;

import es.gossan.kernel.core.exceptions.BusinessErrorCode;
import es.gossan.kernel.core.exceptions.BusinessException;

public class BonoSocialException extends BusinessException {

    private static final long serialVersionUID = 2472899601965953664L;

    public BonoSocialException(String message) {
        super(BusinessErrorCode.ERROR_INTERNO.getCode(), message);
    }

    public BonoSocialException(String cause, Throwable throwable) {
        super(cause, throwable);
    }
}
