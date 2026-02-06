package com.pichincha.cliente.exception.resolver;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.BaseResponseError;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Resolver for ConstraintViolationException
 */
@Component
public final class ConstraintViolationExceptionResolver extends ValidationErrorResolver<ConstraintViolationException> {

    @Override
    protected BaseResponseError buildError(@NonNull ServletWebRequest request,
                                           String requestPath,
                                           @NonNull ConstraintViolationException throwable) {
        BaseResponseError errorModel = createErrorModel(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed: Constraint violations detected"
        );
        
        List<Map<String, String>> violations = createConstraintViolationErrorList(throwable);
        Map<String, Object> data = new HashMap<>();
        data.put("violations", violations);
        data.put("path", requestPath);
        errorModel.setData(data);
        
        return errorModel;
    }

    private List<Map<String, String>> createConstraintViolationErrorList(ConstraintViolationException ex) {
        return ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        ConstraintViolation::getPropertyPath,
                        error -> error,
                        (existing, replacement) -> existing))
                .values().stream()
                .map(error -> {
                    Map<String, String> violation = new HashMap<>();
                    violation.put("field", error.getPropertyPath().toString());
                    violation.put("message", error.getMessage());
                    violation.put("rejectedValue", error.getInvalidValue() != null ? error.getInvalidValue().toString() : "null");
                    return violation;
                })
                .toList();
    }
}
