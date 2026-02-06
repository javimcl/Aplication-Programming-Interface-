package com.pichincha.cliente.exception.resolver;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import lombok.NoArgsConstructor;

/**
 * Base resolver for validation errors
 *
 * @param <T> The throwable type this resolver handles
 */
@NoArgsConstructor
public abstract sealed class ValidationErrorResolver<T extends Throwable> extends ErrorResolver<T> permits ConstraintViolationExceptionResolver, MissingRequestValueExceptionResolver, MissingServletRequestParameterExceptionResolver, NoResourceFoundExceptionResolver, HttpMessageNotReadableExceptionResolver {

    protected BaseResponseError createErrorModel(Integer statusCode, String message) {
        BaseResponseError error = new BaseResponseError();
        error.setCode(statusCode);
        error.setMessage(message);
        return error;
    }
}
