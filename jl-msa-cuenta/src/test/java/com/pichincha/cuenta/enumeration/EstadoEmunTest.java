package com.pichincha.cuenta.enumeration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EstadoEmunTest {

    @Test
    void getDescripcionShouldReturnActivoForActivo() {
        // Act
        String descripcion = EstadoEmun.ACTIVO.getDescripcion();

        // Assert
        assertEquals("True", descripcion);
    }

    @Test
    void getDescripcionShouldReturnInactivoForInactivo() {
        // Act
        String descripcion = EstadoEmun.INACTIVO.getDescripcion();

        // Assert
        assertEquals("False", descripcion);
    }

    @Test
    void valuesShouldReturnAllEnumValues() {
        // Act
        EstadoEmun[] values = EstadoEmun.values();

        // Assert
        assertNotNull(values);
        assertEquals(2, values.length);
        assertTrue(java.util.Arrays.asList(values).contains(EstadoEmun.ACTIVO));
        assertTrue(java.util.Arrays.asList(values).contains(EstadoEmun.INACTIVO));
    }

    @Test
    void valueOfShouldReturnCorrectEnumForValidName() {
        // Act
        EstadoEmun estado = EstadoEmun.valueOf("ACTIVO");

        // Assert
        assertNotNull(estado);
        assertEquals(EstadoEmun.ACTIVO, estado);
    }
}
