package es.gossan.be.core.exceptions.http;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.INTERNAL_SERVER_ERROR, reason = "Internal Server Error")
public class InternalServerErrorException extends RuntimeException {

    private static final long serialVersionUID = 5881142856711421407L;

    public InternalServerErrorException() {
        super();
    }

}