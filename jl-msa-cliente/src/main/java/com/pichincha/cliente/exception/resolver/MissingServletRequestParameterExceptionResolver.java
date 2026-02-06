package com.pichincha.cliente.exception.resolver;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.Map;

@Component
public final class MissingServletRequestParameterExceptionResolver extends ValidationErrorResolver<MissingServletRequestParameterException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           final String requestPath,
                                           @NonNull MissingServletRequestParameterException throwable) {
        final var errorModel = createErrorModel(
                HttpStatus.BAD_REQUEST.value(),
                "Missing required parameter: " + throwable.getParameterName()
        );
        
        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("missingParameter", throwable.getParameterName());
        data.put("parameterType", throwable.getParameterType());
        data.put("details", throwable.getMessage());
        errorModel.setData(data);
        
        return errorModel;
    }
}
