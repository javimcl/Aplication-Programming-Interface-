package com.pichincha.cuenta.exception;

import lombok.Getter;

/**
 * Excepción para indicar conflictos de recursos (409 Conflict).
 * Se usa cuando se intenta crear un recurso que ya existe.
 */
@Getter
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
