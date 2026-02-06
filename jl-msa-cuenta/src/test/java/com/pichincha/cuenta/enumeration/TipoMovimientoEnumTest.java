package com.pichincha.cuenta.enumeration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TipoMovimientoEnumTest {

    @Test
    void getDescripcionShouldReturnCreditoForCredito() {
        // Act
        String descripcion = TipoMovimientoEnum.CREDITO.getDescripcion();

        // Assert
        assertEquals("credito", descripcion);
    }

    @Test
    void getDescripcionShouldReturnDebitoForDebito() {
        // Act
        String descripcion = TipoMovimientoEnum.DEBITO.getDescripcion();

        // Assert
        assertEquals("debito", descripcion);
    }

    @Test
    void valuesShouldReturnAllEnumValues() {
        // Act
        TipoMovimientoEnum[] values = TipoMovimientoEnum.values();

        // Assert
        assertNotNull(values);
        assertEquals(2, values.length);
        assertTrue(java.util.Arrays.asList(values).contains(TipoMovimientoEnum.CREDITO));
        assertTrue(java.util.Arrays.asList(values).contains(TipoMovimientoEnum.DEBITO));
    }

    @Test
    void valueOfShouldReturnCorrectEnumForValidName() {
        // Act
        TipoMovimientoEnum tipo = TipoMovimientoEnum.valueOf("CREDITO");

        // Assert
        assertNotNull(tipo);
        assertEquals(TipoMovimientoEnum.CREDITO, tipo);
    }
}
