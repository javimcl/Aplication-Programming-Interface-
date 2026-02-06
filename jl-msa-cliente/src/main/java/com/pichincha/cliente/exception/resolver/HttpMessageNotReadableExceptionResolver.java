package com.pichincha.cliente.exception.resolver;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolver for HttpMessageNotReadableException
 */
@Component
public final class HttpMessageNotReadableExceptionResolver extends ValidationErrorResolver<HttpMessageNotReadableException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull HttpMessageNotReadableException throwable) {
        BaseResponseError errorModel = createErrorModel(
                HttpStatus.BAD_REQUEST.value(),
                "Invalid request body: " + extractErrorMessage(throwable)
        );

        Map<String, Object> data = new HashMap<>();
        data.put("path", requestPath);
        data.put("details", throwable.getMessage());
        data.put("error", "Invalid JSON format or value");
        errorModel.setData(data);

        return errorModel;
    }

    private String extractErrorMessage(HttpMessageNotReadableException throwable) {
        String message = throwable.getMessage();
        if (message == null) {
            return "Malformed JSON request";
        }

        // Extract meaningful error message
        if (message.contains("Cannot construct instance")) {
            int problemIndex = message.indexOf("problem:");
            if (problemIndex != -1) {
                String problemMsg = message.substring(problemIndex + 9);
                int endIndex = problemMsg.indexOf(";");
                if (endIndex != -1) {
                    return problemMsg.substring(0, endIndex).trim();
                }
                return problemMsg.trim();
            }
        }

        if (message.contains("JSON parse error")) {
            return "Invalid JSON format or value";
        }

        return "Malformed JSON request";
    }
}
