package com.pichincha.cliente.exception;

public class ClienteException extends RuntimeException {

    private static final long serialVersionUID = 3263046821289003394L;

    public ClienteException() {
        super();
    }

    public ClienteException(String message, Throwable cause) {
        super(message, cause);
    }

    public ClienteException(Throwable cause) {
        super(cause);
    }

    public ClienteException(String message) {
        super(message);
    }
}
