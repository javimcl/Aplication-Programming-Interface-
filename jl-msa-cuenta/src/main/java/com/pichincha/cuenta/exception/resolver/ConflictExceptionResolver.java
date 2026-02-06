package com.pichincha.cuenta.exception.resolver;

import com.pichincha.cuenta.exception.ConflictException;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.BaseResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolver para ConflictException (409 Conflict).
 * Maneja conflictos cuando se intenta crear un recurso que ya existe.
 */
@Component
public final class ConflictExceptionResolver extends ErrorResolver<ConflictException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull ConflictException throwable) {
        BaseResponseError error = new BaseResponseError();
        error.setCode(HttpStatus.CONFLICT.value());
        error.setMessage(throwable.getMessage());
        
        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("error", HttpStatus.CONFLICT.getReasonPhrase());
        error.setData(data);
        
        return error;
    }
}
