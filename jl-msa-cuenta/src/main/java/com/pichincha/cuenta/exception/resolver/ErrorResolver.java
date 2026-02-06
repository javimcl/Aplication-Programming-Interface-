package com.pichincha.cuenta.exception.resolver;

import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.BaseResponseError;
import lombok.Getter;
import org.springframework.lang.NonNull;
import org.springframework.web.context.request.ServletWebRequest;

import java.net.URI;

@Getter
public abstract sealed class ErrorResolver<T extends Throwable> permits ResourceNotFoundExceptionResolver, UnexpectedErrorResolver, ValidationErrorResolver, HttpRequestMethodNotSupportedExceptionResolver, CuentaExceptionResolver, ConflictExceptionResolver {


    protected abstract BaseResponseError buildError(@NonNull ServletWebRequest exchange,
                                                    final String requestPath,
                                                    @NonNull final T throwable);

    public BaseResponseError apply(final ServletWebRequest request, final T throwable) {
        String requestUri = request.getRequest().getRequestURI();
        String requestPath = requestUri != null ? URI.create(requestUri).toString() : null;
        return buildError(request, requestPath, throwable);
    }
}
