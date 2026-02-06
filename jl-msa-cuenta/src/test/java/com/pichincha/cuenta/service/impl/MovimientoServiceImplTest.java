package com.pichincha.cuenta.service.impl;

import com.pichincha.cuenta.clients.ClienteClientRest;
import com.pichincha.cuenta.controller.dto.ReporteDto;
import com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto;
import com.pichincha.cuenta.enumeration.TipoMovimientoEnum;
import com.pichincha.cuenta.exception.CuentaException;
import com.pichincha.cuenta.model.ClienteModel;
import com.pichincha.cuenta.model.entity.Cuenta;
import com.pichincha.cuenta.model.entity.Movimiento;
import com.pichincha.cuenta.repository.CuentaRepository;
import com.pichincha.cuenta.repository.MovimientoRepository;
import com.pichincha.cuenta.service.CuentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private CuentaService cuentaService;

    @Mock
    private ClienteClientRest clienteRest;

    @InjectMocks
    private MovimientoServiceImpl movimientoService;

    private MovimientoEntradaDto movimientoEntradaDto;
    private Cuenta cuenta;
    private Movimiento movimiento;
    private ClienteModel clienteModel;

    @BeforeEach
    void setUp() {
        movimientoEntradaDto = new MovimientoEntradaDto();
        movimientoEntradaDto.setNumeroCuenta("123456");
        movimientoEntradaDto.setTipoMovimiento(TipoMovimientoEnum.CREDITO.getDescripcion());
        movimientoEntradaDto.setValor(100.0);

        cuenta = Cuenta.builder()
                .idCuenta(1L)
                .numeroCuenta("123456")
                .saldoInicial(new BigDecimal("1000.00"))
                .tipoCuenta("Ahorros")
                .idCliente(1L)
                .build();

        movimiento = Movimiento.builder()
                .idMovimiento(1L)
                .idCuenta(1L)
                .cuenta(cuenta)
                .tipoMovimiento(TipoMovimientoEnum.CREDITO.getDescripcion())
                .valor(new BigDecimal("100.00"))
                .saldo(new BigDecimal("1100.00"))
                .saldoAnterior(new BigDecimal("1000.00"))
                .fecha(new Date())
                .build();

        clienteModel = new ClienteModel();
        clienteModel.setClienteId(1L);
        clienteModel.setIdentificacion("1234567890");
        clienteModel.setNombre("Juan Perez");
    }

    @Test
    void createShouldReturnMovimientoWhenCreditoIsValid() throws CuentaException {
        // Arrange
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);
        when(movimientoRepository.save(any(Movimiento.class))).thenReturn(movimiento);

        // Act
        Movimiento result = movimientoService.create(movimientoEntradaDto);

        // Assert
        assertNotNull(result);
        verify(cuentaService).obtenerPorNumeroCuenta("123456");
        verify(cuentaRepository).save(any(Cuenta.class));
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void createShouldReturnMovimientoWhenDebitoIsValid() throws CuentaException {
        // Arrange
        movimientoEntradaDto.setTipoMovimiento(TipoMovimientoEnum.DEBITO.getDescripcion());
        movimientoEntradaDto.setValor(100.0);
        
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);
        when(movimientoRepository.save(any(Movimiento.class))).thenReturn(movimiento);

        // Act
        Movimiento result = movimientoService.create(movimientoEntradaDto);

        // Assert
        assertNotNull(result);
        verify(cuentaService).obtenerPorNumeroCuenta("123456");
        verify(cuentaRepository).save(any(Cuenta.class));
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void createShouldThrowCuentaExceptionWhenCuentaNotExists() {
        // Arrange
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.create(movimientoEntradaDto));
        
        assertTrue(exception.getMessage().contains("La cuenta no existe"));
        verify(cuentaService).obtenerPorNumeroCuenta("123456");
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void createShouldThrowCuentaExceptionWhenTipoMovimientoIsInvalid() {
        // Arrange
        movimientoEntradaDto.setTipoMovimiento("INVALIDO");
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.create(movimientoEntradaDto));
        
        assertTrue(exception.getMessage().contains("Tipo de movimiento inválido"));
    }

    @Test
    void createShouldThrowCuentaExceptionWhenSaldoInsuficiente() {
        // Arrange
        movimientoEntradaDto.setTipoMovimiento(TipoMovimientoEnum.DEBITO.getDescripcion());
        movimientoEntradaDto.setValor(2000.0); // Mayor al saldo disponible
        
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.create(movimientoEntradaDto));
        
        assertTrue(exception.getMessage().contains("Saldo no disponible"));
    }

    @Test
    void createShouldThrowCuentaExceptionWhenSaldoIsZero() {
        // Arrange
        cuenta.setSaldoInicial(BigDecimal.ZERO);
        movimientoEntradaDto.setTipoMovimiento(TipoMovimientoEnum.DEBITO.getDescripcion());
        movimientoEntradaDto.setValor(100.0);
        
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.create(movimientoEntradaDto));
        
        assertTrue(exception.getMessage().contains("Saldo no disponible"));
    }

    @Test
    void obtenerPorNumeroCuentaShouldReturnListWhenCuentaExists() throws CuentaException {
        // Arrange
        List<Movimiento> movimientos = Arrays.asList(movimiento);
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.findByIdCuenta(anyLong())).thenReturn(movimientos);

        // Act
        List<Movimiento> result = movimientoService.obtenerPorNumeroCuenta("123456");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(cuentaRepository).findByNumeroCuenta("123456");
        verify(movimientoRepository).findByIdCuenta(1L);
    }

    @Test
    void obtenerPorNumeroCuentaShouldThrowCuentaExceptionWhenCuentaNotExists() {
        // Arrange
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.obtenerPorNumeroCuenta("123456"));
        
        assertTrue(exception.getMessage().contains("La cuenta no existe"));
        verify(cuentaRepository).findByNumeroCuenta("123456");
    }

    @Test
    void updateShouldReturnMovimientoWhenValidInput() throws CuentaException {
        // Arrange
        List<Movimiento> movimientos = Arrays.asList(movimiento);
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.findByIdCuenta(anyLong())).thenReturn(movimientos);
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);
        when(movimientoRepository.save(any(Movimiento.class))).thenReturn(movimiento);

        // Act
        Movimiento result = movimientoService.update(movimientoEntradaDto);

        // Assert
        assertNotNull(result);
        verify(cuentaService).obtenerPorNumeroCuenta("123456");
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void updateShouldThrowCuentaExceptionWhenCuentaNotExists() {
        // Arrange
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.update(movimientoEntradaDto));
        
        assertTrue(exception.getMessage().contains("La cuenta no existe"));
    }

    @Test
    void updateShouldThrowCuentaExceptionWhenNoMovimientosExist() {
        // Arrange
        when(cuentaService.obtenerPorNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.findByIdCuenta(anyLong())).thenReturn(new ArrayList<>());

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.update(movimientoEntradaDto));
        
        assertTrue(exception.getMessage().contains("No existen movimientos"));
    }

    @Test
    void deleteByIdMovimientoShouldDeleteWhenMovimientoExists() throws CuentaException {
        // Arrange
        when(movimientoRepository.findById(anyLong())).thenReturn(Optional.of(movimiento));
        doNothing().when(movimientoRepository).deleteByIdMovimiento(anyLong());

        // Act
        movimientoService.deleteByIdMovimiento(1L);

        // Assert
        verify(movimientoRepository).findById(1L);
        verify(movimientoRepository).deleteByIdMovimiento(1L);
    }

    @Test
    void deleteByIdMovimientoShouldThrowCuentaExceptionWhenMovimientoNotExists() {
        // Arrange
        when(movimientoRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.deleteByIdMovimiento(1L));
        
        assertTrue(exception.getMessage().contains("No se puede eliminar el registro"));
        verify(movimientoRepository).findById(1L);
        verify(movimientoRepository, never()).deleteByIdMovimiento(anyLong());
    }

    @Test
    void generarReporteShouldThrowCuentaExceptionWhenFechaIsEmpty() {
        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.generarReporte("1234567890", ""));
        
        assertTrue(exception.getMessage().contains("Fechas Obligatorias"));
    }

    @Test
    void generarReporteShouldThrowCuentaExceptionWhenFechaFormatIsInvalid() {
        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.generarReporte("1234567890", "2024-01-01"));
        
        assertTrue(exception.getMessage().contains("Coloque dos fechas"));
    }

    @Test
    void generarReportePorRangoFechasShouldThrowCuentaExceptionWhenFechasAreEmpty() {
        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.generarReportePorRangoFechas("1234567890", "", ""));
        
        assertTrue(exception.getMessage().contains("Fechas de inicio y fin son obligatorias"));
    }

    @Test
    void generarReportePorRangoFechasShouldThrowCuentaExceptionWhenClienteNotFound() {
        // Arrange
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(HttpStatus.NOT_FOUND));

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.generarReportePorRangoFechas("1234567890", "2024-01-01", "2024-01-31"));
        
        assertTrue(exception.getMessage().contains("Cliente no encontrado"));
    }

    @Test
    void generarReportePorRangoFechasShouldThrowCuentaExceptionWhenFechaInicialAfterFechaFinal() {
        // Arrange
        // No se necesita mock porque la validación de fechas ocurre antes de llamar al cliente REST

        // Act & Assert
        CuentaException exception = assertThrows(CuentaException.class,
                () -> movimientoService.generarReportePorRangoFechas("1234567890", "2024-01-31", "2024-01-01"));
        
        assertTrue(exception.getMessage().contains("La fecha de inicio no puede ser posterior"));
    }
}
