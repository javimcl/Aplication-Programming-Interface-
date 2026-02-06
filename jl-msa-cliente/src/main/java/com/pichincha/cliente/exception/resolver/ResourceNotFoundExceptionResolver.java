package com.pichincha.cliente.exception.resolver;


import com.pichincha.cliente.exception.ResourceNotFoundException;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;

import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolver for ResourceNotFoundException
 */
@Component
public final class ResourceNotFoundExceptionResolver extends ErrorResolver<ResourceNotFoundException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull ResourceNotFoundException throwable) {
        BaseResponseError error = new BaseResponseError();
        error.setCode(HttpStatus.NOT_FOUND.value());
        error.setMessage(throwable.getMessage());
        
        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("error", HttpStatus.NOT_FOUND.getReasonPhrase());
        error.setData(data);
        
        return error;
    }

}
