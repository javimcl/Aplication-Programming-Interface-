package com.pichincha.cliente.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
    void constructorWithMessageShouldCreateExceptionWithMessage() {
        // Arrange
        String message = "Recurso no encontrado";

        // Act
        ResourceNotFoundException exception = new ResourceNotFoundException(message);

        // Assert
        assertNotNull(exception);
        assertEquals(message, exception.getMessage());
    }

    @Test
    void exceptionShouldBeThrowable() {
        // Arrange
        ResourceNotFoundException exception = new ResourceNotFoundException("Test");

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            throw exception;
        });
    }

    @Test
    void exceptionShouldBeRuntimeException() {
        // Arrange
        ResourceNotFoundException exception = new ResourceNotFoundException("Test");

        // Assert
        assertTrue(exception instanceof RuntimeException);
    }
}
