package com.pichincha.cliente.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteExceptionTest {

    @Test
    void constructorWithMessageShouldCreateExceptionWithMessage() {
        // Arrange
        String message = "Error en cliente";

        // Act
        ClienteException exception = new ClienteException(message);

        // Assert
        assertNotNull(exception);
        assertEquals(message, exception.getMessage());
    }

    @Test
    void exceptionShouldBeThrowable() {
        // Arrange
        ClienteException exception = new ClienteException("Test");

        // Act & Assert
        assertThrows(ClienteException.class, () -> {
            throw exception;
        });
    }

    @Test
    void exceptionShouldBeRuntimeException() {
        // Arrange
        ClienteException exception = new ClienteException("Test");

        // Assert
        assertTrue(exception instanceof RuntimeException);
    }
}
