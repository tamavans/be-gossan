package es.gossan.be.config;

import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.be.core.exceptions.UnprocessableEntity;
import es.gossan.be.core.exceptions.http.BadRequestException;
import es.gossan.be.core.exceptions.http.NotFoundRequestException;
import es.gossan.be.core.exceptions.http.ServiceUnavailableException;

@ControllerAdvice
public class SpringHandleErrors extends ResponseEntityExceptionHandler {

    private static final Logger logger = Logger.getLogger(SpringHandleErrors.class);

    private class UnprocessableEntityReturn {
        private String message;
        private String type;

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
    }

    @Autowired
    ObjectMapper objectMapper;

    @ExceptionHandler(value = { UnprocessableEntity.class })
    protected ResponseEntity<Object> handleRuleError(RuntimeException runtimeException, WebRequest request) {
        try {
            if (runtimeException.getCause() != null) {

                UnprocessableEntityReturn unprocessableEntityReturn = new UnprocessableEntityReturn();
                unprocessableEntityReturn.setType(runtimeException.getCause().getClass().getSimpleName());
                unprocessableEntityReturn.setMessage(runtimeException.getMessage());

                HttpHeaders httpHeaders = new HttpHeaders();
                httpHeaders.add(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString());

                return handleExceptionInternal(runtimeException, objectMapper.writeValueAsString(unprocessableEntityReturn), httpHeaders,
                        HttpStatus.UNPROCESSABLE_ENTITY, request);

            } else {
                return handleExceptionInternal(runtimeException, runtimeException.getMessage(), new HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY,
                        request);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return handleExceptionInternal(runtimeException, runtimeException.getMessage(), new HttpHeaders(), HttpStatus.UNPROCESSABLE_ENTITY,
                    request);
        }
    }

    @ExceptionHandler(value = { BadRequestException.class, NotFoundRequestException.class, ServiceUnavailableException.class })
    protected ResponseEntity<Object> handleInternalError(RuntimeException ex, WebRequest request) {
        return handleExceptionInternal(ex, ex.getMessage(), new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }
}
