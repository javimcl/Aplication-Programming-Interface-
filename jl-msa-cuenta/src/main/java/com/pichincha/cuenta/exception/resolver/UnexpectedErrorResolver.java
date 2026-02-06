package com.pichincha.cuenta.exception.resolver;


import java.util.HashMap;
import java.util.Map;

import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.BaseResponseError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;

/**
 * Resolver for unexpected errors
 */
@Slf4j
@Component
public final class UnexpectedErrorResolver extends ErrorResolver<Throwable> {

    @NonNull
    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           final String requestPath,
                                           @NonNull final Throwable throwable) {
        log.error("Unexpected error occurred", throwable);
        
        BaseResponseError error = new BaseResponseError();
        error.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.setMessage("Internal server error: An unexpected error has occurred");
        
        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("error", throwable.getClass().getSimpleName());
        data.put("details", throwable.getMessage());
        error.setData(data);
        
        return error;
    }
}
