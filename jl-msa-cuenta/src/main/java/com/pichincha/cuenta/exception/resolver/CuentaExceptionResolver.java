package com.pichincha.cuenta.exception.resolver;

import com.pichincha.cuenta.exception.CuentaException;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.BaseResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolver for ClienteException
 */
@Component
public final class CuentaExceptionResolver extends ErrorResolver<CuentaException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull CuentaException throwable) {
        BaseResponseError error = new BaseResponseError();
        error.setCode(HttpStatus.CONFLICT.value());
        error.setMessage(throwable.getMessage() != null ? throwable.getMessage() : "Error en la operación del cliente");
        
        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("error", "ClienteException");
        if (throwable.getCause() != null) {
            data.put("cause", throwable.getCause().getMessage());
        }
        error.setData(data);
        
        return error;
    }
}
