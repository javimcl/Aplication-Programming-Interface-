package com.pichincha.cliente.exception.resolver;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolver for MissingRequestHeaderException
 */
@Component
public final class MissingRequestValueExceptionResolver extends ValidationErrorResolver<MissingRequestHeaderException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull MissingRequestHeaderException throwable) {
        BaseResponseError errorModel = createErrorModel(
                HttpStatus.BAD_REQUEST.value(),
                "Missing required header: " + throwable.getHeaderName()
        );

        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("missingHeader", throwable.getHeaderName());
        data.put("details", throwable.getMessage());
        errorModel.setData(data);

        return errorModel;
    }
}
