package com.pichincha.cliente.exception;

import com.pichincha.cliente.exception.handler.ErrorResolverHandler;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;


@ControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final ErrorResolverHandler<Throwable> errorResolverHandler;

    public static final String TITLE_BAD_REQUEST = "Bad Request";
    public static final String ERROR_FORMAT_CONSTRAINT_EXCEPTION = "%s: must be valid";

    @ExceptionHandler({
            NoResourceFoundException.class,
            ConstraintViolationException.class,
            MissingRequestHeaderException.class,
            MissingServletRequestParameterException.class,
            HttpRequestMethodNotSupportedException.class,
            HttpMessageNotReadableException.class,
            ResourceNotFoundException.class,
            ClienteException.class,
    })
    public ResponseEntity<BaseResponseError> handleWithErrorResolver(Exception exception,
                                                                     ServletWebRequest request) {
        return errorResolverHandler.handleException(exception, request);
    }

    // Fallback handler for any other exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponseError> handleGenericException(Exception exception,
                                                                    ServletWebRequest request) {
        log.error("Unhandled exception: {}", exception.getMessage(), exception);
        return errorResolverHandler.handleException(exception, request);
    }
}
