package es.gossan.be.core.exceptions.http;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.SERVICE_UNAVAILABLE, reason = "Service Unavailable")
public class ServiceUnavailableException extends RuntimeException {

    /**
     * 
     */
    private static final long serialVersionUID = -2639151121070018269L;

    public ServiceUnavailableException() {
    }

}
