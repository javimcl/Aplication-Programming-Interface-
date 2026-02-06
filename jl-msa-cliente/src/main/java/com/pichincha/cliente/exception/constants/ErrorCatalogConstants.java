package com.pichincha.cliente.exception.constants;

/**
 * Constants for Error Catalog
 */
public final class ErrorCatalogConstants {

    private ErrorCatalogConstants() {
        // Private constructor to prevent instantiation
    }

    // Exception Keys
    public static final String CONSTRAINT_EXCEPTION = "constraintViolationException";
    public static final String MISSING_REQUEST_VALUE_EXCEPTION = "missingRequestHeaderException";
    public static final String METHOD_ARGUMENT_NOT_VALID_EXCEPTION = "methodArgumentNotValidException";
    public static final String HTTP_MESSAGE_NOT_READABLE_EXCEPTION = "httpMessageNotReadableException";
    public static final String NOT_FOUND_EXCEPTION = "notFoundException";
    public static final String MISSING_HEADERS_EXCEPTION = "missingHeadersException";
    public static final String METHOD_NOT_ALLOWED_EXCEPTION = "methodNotAllowedException";
    public static final String MISSING_REQUEST_PARAMETER_VALUE_EXCEPTION = "badRequestException";

    // Field Names
    public static final String TITLE = "title";
    public static final String DETAIL = "detail";
    public static final String STATUS_CODE = "statusCode";
    public static final String RESOURCE = "resource";
    public static final String COMPONENT = "component";
    public static final String BACKEND = "backend";


    // Default Exception Messages
    public static final String UNEXPECTED_ERROR_TITLE = "Unexpected error";
    public static final String UNEXPECTED_ERROR_DETAIL = "An unexpected error has occurred";
    public static final String BAD_REQUEST_TITLE = "Bad Request";
}
