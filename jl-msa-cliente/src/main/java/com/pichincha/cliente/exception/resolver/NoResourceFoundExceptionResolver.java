package com.pichincha.cliente.exception.resolver;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolver for NoResourceFoundException
 */
@Component
public final class NoResourceFoundExceptionResolver extends ValidationErrorResolver<NoResourceFoundException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull NoResourceFoundException throwable) {
        BaseResponseError errorModel = createErrorModel(
                HttpStatus.NOT_FOUND.value(),
                "Resource not found: " + throwable.getResourcePath()
        );

        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("resource", throwable.getResourcePath());
        data.put("details", throwable.getMessage());
        errorModel.setData(data);

        return errorModel;
    }
}
