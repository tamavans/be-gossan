package es.gossan.be.config;

import org.apache.hc.core5.http.ContentType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.ConflictException;
import es.gossan.be.core.exceptions.http.InternalServerErrorException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;

@ControllerAdvice
public class SpringHandleErrors extends ResponseEntityExceptionHandler {

    private class UnprocessableEntityReturn {
        private String message;
        private String type;
        private String code;

        @SuppressWarnings("unused")
        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        @SuppressWarnings("unused")
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        @SuppressWarnings("unused")
        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }

    @ExceptionHandler(value = { UnprocessableEntity.class })
    protected ResponseEntity<Object> handleUnprocessableEntity(UnprocessableEntity unprocessableEntity, WebRequest request) {
        try {
            if (unprocessableEntity.getCode() == null) {
                HttpHeaders httpHeaders = new HttpHeaders();
                httpHeaders.add(HttpHeaders.CONTENT_TYPE, ContentType.TEXT_PLAIN.toString());

                return handleExceptionInternal(unprocessableEntity, unprocessableEntity.getMessage(), httpHeaders, HttpStatus.UNPROCESSABLE_ENTITY,
                        request);
            } else {
                UnprocessableEntityReturn unprocessableEntityReturn = new UnprocessableEntityReturn();
                unprocessableEntityReturn.setType(unprocessableEntity.getType());
                unprocessableEntityReturn.setMessage(unprocessableEntity.getMessage());

                unprocessableEntityReturn.setCode(unprocessableEntity.getCode());

                HttpHeaders httpHeaders = new HttpHeaders();
                httpHeaders.add(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

                return handleExceptionInternal(unprocessableEntity, unprocessableEntityReturn, httpHeaders, HttpStatus.UNPROCESSABLE_ENTITY, request);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return handleExceptionInternal(unprocessableEntity, unprocessableEntity.getMessage(), new HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY,
                    request);
        }
    }

    @ExceptionHandler(value = { BadRequestException.class })
    protected ResponseEntity<Object> handleBadRequestException(RuntimeException ex, WebRequest request) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.CONTENT_TYPE, ContentType.TEXT_PLAIN.toString());

        return handleExceptionInternal(ex, ex.getMessage(), httpHeaders, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(value = { ServiceUnavailableException.class })
    protected ResponseEntity<Object> handleServiceUnavailableException(RuntimeException ex, WebRequest request) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.CONTENT_TYPE, ContentType.TEXT_PLAIN.toString());

        return handleExceptionInternal(ex, ex.getMessage(), httpHeaders, HttpStatus.SERVICE_UNAVAILABLE, request);
    }

    @ExceptionHandler(value = { InternalServerErrorException.class })
    protected ResponseEntity<Object> handleInternalServerErrorException(RuntimeException ex, WebRequest request) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.CONTENT_TYPE, ContentType.TEXT_PLAIN.toString());

        return handleExceptionInternal(ex, ex.getMessage(), httpHeaders, HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @ExceptionHandler(value = { ConflictException.class })
    protected ResponseEntity<Object> handleConflictException(RuntimeException ex, WebRequest request) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.CONTENT_TYPE, ContentType.TEXT_PLAIN.toString());

        return handleExceptionInternal(ex, ex.getMessage(), httpHeaders, HttpStatus.CONFLICT, request);
    }

}
