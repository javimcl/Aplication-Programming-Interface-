package com.pichincha.cuenta.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConflictExceptionTest {

    @Test
    void constructorWithMessageShouldCreateExceptionWithMessage() {
        // Arrange
        String message = "Conflicto detectado";

        // Act
        ConflictException exception = new ConflictException(message);

        // Assert
        assertNotNull(exception);
        assertEquals(message, exception.getMessage());
    }

    @Test
    void exceptionShouldBeThrowable() {
        // Arrange
        ConflictException exception = new ConflictException("Test");

        // Act & Assert
        assertThrows(ConflictException.class, () -> {
            throw exception;
        });
    }

    @Test
    void exceptionShouldBeRuntimeException() {
        // Arrange
        ConflictException exception = new ConflictException("Test");

        // Assert
        assertTrue(exception instanceof RuntimeException);
    }
}
