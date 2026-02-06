package com.pichincha.cuenta.exception.handler;


import com.pichincha.cuenta.exception.ConflictException;
import com.pichincha.cuenta.exception.CuentaException;
import com.pichincha.cuenta.exception.ResourceNotFoundException;
import com.pichincha.cuenta.exception.resolver.ErrorResolver;
import com.pichincha.cuenta.exception.resolver.UnexpectedErrorResolver;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.BaseResponseError;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;
import java.util.stream.Stream;

/**
 * Service for handling exceptions using the ErrorResolver pattern
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ErrorResolverHandler<T extends Throwable> {

    private final Map<Class<T>, ErrorResolver<T>> resolverMap;
    private final UnexpectedErrorResolver unexpectedErrorResolver;

    // Mapeo de excepciones a status codes HTTP
    private static final Map<Class<? extends Throwable>, HttpStatus> STATUS_CODE_MAP = Map.ofEntries(
            Map.entry(NoResourceFoundException.class, HttpStatus.NOT_FOUND),
            Map.entry(ConstraintViolationException.class, HttpStatus.BAD_REQUEST),
            Map.entry(MissingRequestHeaderException.class, HttpStatus.BAD_REQUEST),
            Map.entry(MissingServletRequestParameterException.class, HttpStatus.BAD_REQUEST),
            Map.entry(HttpRequestMethodNotSupportedException.class, HttpStatus.METHOD_NOT_ALLOWED),
            Map.entry(HttpMessageNotReadableException.class, HttpStatus.BAD_REQUEST),
            Map.entry(ResourceNotFoundException.class, HttpStatus.NOT_FOUND),
            Map.entry(CuentaException.class, HttpStatus.CONFLICT),
            Map.entry(ConflictException.class, HttpStatus.CONFLICT)
    );

    @SuppressWarnings("unchecked")
    public ResponseEntity<BaseResponseError> handleException(@NonNull Exception throwable,
                                                             @NonNull ServletWebRequest servletWebRequest) {

        ErrorResolver<T> resolver = getErrorResolver(throwable);
        BaseResponseError errorModel = resolver.apply(servletWebRequest, (T) throwable);

        // Establecer el Content-Type de forma segura
        setContentTypeSafely(servletWebRequest);

        // Obtener el status code apropiado
        HttpStatus httpStatus = getHttpStatusForException(throwable);

        // Establecer el status code de forma segura
        setStatusCodeSafely(servletWebRequest, httpStatus);

        return new ResponseEntity<>(errorModel, httpStatus);
    }

    private static void setContentTypeSafely(@NonNull ServletWebRequest servletWebRequest) {
        var response = servletWebRequest.getResponse();
        if (response != null) {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        }

    }

    private static HttpStatus getHttpStatusForException(@NonNull Throwable throwable) {
        return STATUS_CODE_MAP.getOrDefault(throwable.getClass(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private static void setStatusCodeSafely(@NonNull ServletWebRequest servletWebRequest, @NonNull HttpStatus httpStatus) {
        var response = servletWebRequest.getResponse();
        if (response != null) {
            response.setStatus(httpStatus.value());
        }
    }

    private ErrorResolver<T> getErrorResolver(Throwable throwable) {
        ErrorResolver<T> resolver = resolverMap.get(throwable.getClass());
        if (resolver != null) {
            return resolver;
        }
        return getFallbackErrorResolver(throwable, ConstraintViolationException.class);
    }

    @SafeVarargs
    @NonNull
    @SuppressWarnings("unchecked")
    private ErrorResolver<T> getFallbackErrorResolver(@NonNull final Throwable throwable,
                                                      @NonNull final Class<? extends Throwable>... classes) {
        return Stream.of(classes)
                .filter(theClass -> theClass.isInstance(throwable))
                .findFirst()
                .map(clazz -> resolverMap.getOrDefault(clazz, (ErrorResolver<T>) unexpectedErrorResolver))
                .orElse((ErrorResolver<T>) unexpectedErrorResolver);
    }
}
