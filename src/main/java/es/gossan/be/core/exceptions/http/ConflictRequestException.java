package es.gossan.be.core.exceptions.http;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.CONFLICT, reason = "Conflict")
public class ConflictRequestException extends RuntimeException {

    /**
     * 
     */
    private static final long serialVersionUID = 5449096262039971646L;

    public ConflictRequestException() {
    }

}
