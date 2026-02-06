package com.pichincha.cuenta.exception;

public class CuentaException extends RuntimeException {

    private static final long serialVersionUID = 3263046821289003394L;

    public CuentaException(Throwable cause) {
        super(cause);
    }

    public CuentaException(String message) {
        super(message);
    }
}
