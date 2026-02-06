package com.pichincha.cuenta.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CuentaExceptionTest {

    @Test
    void constructorWithMessageShouldCreateExceptionWithMessage() {
        // Arrange
        String message = "Error en cuenta";

        // Act
        CuentaException exception = new CuentaException(message);

        // Assert
        assertNotNull(exception);
        assertEquals(message, exception.getMessage());
    }

    @Test
    void constructorWithCauseShouldCreateExceptionWithCause() {
        // Arrange
        CuentaException cause = new CuentaException("Causa original");

        // Act
        CuentaException exception = new CuentaException(cause);

        // Assert
        assertNotNull(exception);
        assertNotNull(exception.getCause());
        assertEquals("Causa original", exception.getCause().getMessage());
    }

    @Test
    void exceptionShouldBeThrowable() {
        // Arrange
        CuentaException exception = new CuentaException("Test");

        // Act & Assert
        assertThrows(CuentaException.class, () -> {
            throw exception;
        });
    }
}
