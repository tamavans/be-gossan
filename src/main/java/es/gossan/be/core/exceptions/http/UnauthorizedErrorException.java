package es.gossan.be.core.exceptions.http;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.UNAUTHORIZED, reason = "No tiene permisos para realizar esta acción")
public class UnauthorizedErrorException extends RuntimeException {

    /**
     * 
     */
    private static final long serialVersionUID = 7797341928522035766L;

    public UnauthorizedErrorException() {

    }

}