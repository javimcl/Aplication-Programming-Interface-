package com.pichincha.cuenta.controller;

import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaActualizacionDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaEntradaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaSalidaDto;
import com.pichincha.cuenta.mapper.CuentaMapper;
import com.pichincha.cuenta.service.CuentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuentasApiControllerTest {

    @Mock
    private CuentaService cuentaService;

    @Mock
    private CuentaMapper cuentaMapper;

    @InjectMocks
    private CuentasApiController cuentasApiController;

    private CuentaEntradaDto cuentaEntradaDto;
    private com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto cuentaEntradaDtoInterno;
    private CuentaSalidaDto cuentaSalidaDto;
    private CuentaActualizacionDto cuentaActualizacionDto;

    @BeforeEach
    void setUp() {
        cuentaEntradaDto = new CuentaEntradaDto();
        cuentaEntradaDto.setIdentificacion("1234567890");
        cuentaEntradaDto.setNumeroCuenta("123456");
        cuentaEntradaDto.setSaldoInicial("1000.00");
        cuentaEntradaDto.setTipoCuenta("Ahorros");

        cuentaEntradaDtoInterno = new com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto();
        cuentaEntradaDtoInterno.setIdentificacion("1234567890");
        cuentaEntradaDtoInterno.setNumeroCuenta("123456");
        cuentaEntradaDtoInterno.setSaldoInicial(1000.00);
        cuentaEntradaDtoInterno.setTipoCuenta("Ahorros");

        cuentaSalidaDto = new CuentaSalidaDto();
        cuentaSalidaDto.setIdCuenta(1L);
        cuentaSalidaDto.setNumeroCuenta("123456");
        cuentaSalidaDto.setSaldoInicial(1000.00);
        cuentaSalidaDto.setTipoCuenta("Ahorros");
        cuentaSalidaDto.setEstado("Activo");
        cuentaSalidaDto.setIdentificacion("1234567890");

        cuentaActualizacionDto = new CuentaActualizacionDto();
        cuentaActualizacionDto.setTipoCuenta("Corriente");
        cuentaActualizacionDto.setSaldoInicial("2000.00");
        cuentaActualizacionDto.setEstado("Activo");
    }

    @Test
    void crearCuentaShouldReturnCreatedWhenValidInput() {
        // Arrange
        when(cuentaMapper.toCuentaEntradaInterno(any(CuentaEntradaDto.class)))
                .thenReturn(cuentaEntradaDtoInterno);
        when(cuentaService.create(any(com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto.class)))
                .thenReturn(cuentaSalidaDto);

        // Act
        ResponseEntity<CuentaSalidaDto> response = cuentasApiController.crearCuenta(cuentaEntradaDto);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("123456", response.getBody().getNumeroCuenta());
        verify(cuentaMapper).toCuentaEntradaInterno(any(CuentaEntradaDto.class));
        verify(cuentaService).create(any(com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto.class));
    }

    @Test
    void actualizarCuentaShouldReturnOkWhenValidInput() {
        // Arrange
        when(cuentaService.update(anyLong(), any(CuentaActualizacionDto.class)))
                .thenReturn(cuentaSalidaDto);

        // Act
        ResponseEntity<CuentaSalidaDto> response = cuentasApiController.actualizarCuenta(1L, cuentaActualizacionDto);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("123456", response.getBody().getNumeroCuenta());
        verify(cuentaService).update(1L, cuentaActualizacionDto);
    }

    @Test
    void obtenerCuentasPorClienteShouldReturnOkWithListWhenClienteHasCuentas() {
        // Arrange
        List<CuentaSalidaDto> cuentas = Arrays.asList(cuentaSalidaDto);
        when(cuentaService.obtenerCuentasPorCliente(anyString())).thenReturn(cuentas);

        // Act
        ResponseEntity<List<CuentaSalidaDto>> response = 
                cuentasApiController.obtenerCuentasPorCliente("1234567890");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("123456", response.getBody().get(0).getNumeroCuenta());
        verify(cuentaService).obtenerCuentasPorCliente("1234567890");
    }

    @Test
    void eliminarCuentaShouldReturnNoContentWhenCuentaExists() {
        // Arrange
        doNothing().when(cuentaService).delete(anyLong());

        // Act
        ResponseEntity<Void> response = cuentasApiController.eliminarCuenta(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(cuentaService).delete(1L);
    }
}
