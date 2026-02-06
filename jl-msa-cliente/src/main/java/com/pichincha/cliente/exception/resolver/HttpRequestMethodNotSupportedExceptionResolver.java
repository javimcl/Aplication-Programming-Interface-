package com.pichincha.cliente.exception.resolver;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.Map;

@Component
public final class HttpRequestMethodNotSupportedExceptionResolver extends ErrorResolver<HttpRequestMethodNotSupportedException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull HttpRequestMethodNotSupportedException throwable) {
        BaseResponseError errorModel = new BaseResponseError();
        errorModel.setCode(HttpStatus.METHOD_NOT_ALLOWED.value());
        errorModel.setMessage("Method not allowed: " + request.getRequest().getMethod());

        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("method", request.getRequest().getMethod());
        data.put("supportedMethods", throwable.getSupportedHttpMethods());
        data.put("details", String.format("HTTP method '%s' is not supported for this endpoint.",
                request.getRequest().getMethod()));
        errorModel.setData(data);

        return errorModel;
    }

}
