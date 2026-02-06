package com.pichincha.cuenta.service.impl;

import com.pichincha.cuenta.clients.ClienteClientRest;
import com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto;
import com.pichincha.cuenta.enumeration.EstadoEmun;
import com.pichincha.cuenta.exception.ConflictException;
import com.pichincha.cuenta.exception.ResourceNotFoundException;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaActualizacionDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaSalidaDto;
import com.pichincha.cuenta.mapper.CuentaMapper;
import com.pichincha.cuenta.model.ClienteModel;
import com.pichincha.cuenta.model.entity.Cuenta;
import com.pichincha.cuenta.repository.CuentaRepository;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private ClienteClientRest clienteRest;

    @Mock
    private CuentaMapper cuentaMapper;

    @InjectMocks
    private CuentaServiceImpl cuentaService;

    private CuentaEntradaDto cuentaEntradaDto;
    private Cuenta cuenta;
    private ClienteModel clienteModel;
    private CuentaSalidaDto cuentaSalidaDto;

    @BeforeEach
    void setUp() {
        cuentaEntradaDto = new CuentaEntradaDto();
        cuentaEntradaDto.setIdentificacion("1234567890");
        cuentaEntradaDto.setNumeroCuenta("123456");
        cuentaEntradaDto.setSaldoInicial(1000.00);
        cuentaEntradaDto.setTipoCuenta("Ahorros");

        clienteModel = new ClienteModel();
        clienteModel.setClienteId(1L);
        clienteModel.setIdentificacion("1234567890");
        clienteModel.setEstado(EstadoEmun.ACTIVO.getDescripcion());

        cuenta = Cuenta.builder()
                .idCuenta(1L)
                .numeroCuenta("123456")
                .saldoInicial(new BigDecimal("1000.00"))
                .tipoCuenta("Ahorros")
                .estado(EstadoEmun.ACTIVO.getDescripcion())
                .idCliente(1L)
                .build();

        cuentaSalidaDto = new CuentaSalidaDto();
        cuentaSalidaDto.setIdCuenta(1L);
        cuentaSalidaDto.setNumeroCuenta("123456");
        cuentaSalidaDto.setSaldoInicial(1000.00);
        cuentaSalidaDto.setTipoCuenta("Ahorros");
        cuentaSalidaDto.setEstado(EstadoEmun.ACTIVO.getDescripcion());
    }

    @Test
    void createShouldReturnCuentaSalidaDtoWhenValidInput() {
        // Arrange
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.empty());
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(clienteModel, HttpStatus.OK));
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);
        when(cuentaMapper.toCuentaSalidaDto(any(Cuenta.class))).thenReturn(cuentaSalidaDto);

        // Act
        CuentaSalidaDto result = cuentaService.create(cuentaEntradaDto);

        // Assert
        assertNotNull(result);
        assertEquals("123456", result.getNumeroCuenta());
        assertEquals("1234567890", result.getIdentificacion());
        verify(cuentaRepository).findByNumeroCuenta("123456");
        verify(clienteRest).obtenerClientePorIdentificacion("1234567890");
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    void createShouldThrowConflictExceptionWhenCuentaAlreadyExists() {
        // Arrange
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));

        // Act & Assert
        ConflictException exception = assertThrows(ConflictException.class,
                () -> cuentaService.create(cuentaEntradaDto));
        
        assertTrue(exception.getMessage().contains("Ya existe una cuenta con el número"));
        verify(cuentaRepository).findByNumeroCuenta("123456");
        verify(clienteRest, never()).obtenerClientePorIdentificacion(anyString());
    }

    @Test
    void createShouldThrowResourceNotFoundExceptionWhenClienteNotFound() {
        // Arrange
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.empty());
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cuentaService.create(cuentaEntradaDto));
        
        assertTrue(exception.getMessage().contains("Cliente no encontrado"));
        verify(cuentaRepository).findByNumeroCuenta("123456");
        verify(clienteRest).obtenerClientePorIdentificacion("1234567890");
    }

    @Test
    void createShouldThrowResourceNotFoundExceptionWhenClienteInactivo() {
        // Arrange
        clienteModel.setEstado(EstadoEmun.INACTIVO.getDescripcion());
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.empty());
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(clienteModel, HttpStatus.OK));

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cuentaService.create(cuentaEntradaDto));
        
        assertTrue(exception.getMessage().contains("Cliente encontrado con estado inactivo"));
    }

    @Test
    void createShouldReturnNullWhenClienteResponseIsNotOk() {
        // Arrange
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.empty());
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(HttpStatus.NOT_FOUND));

        // Act
        CuentaSalidaDto result = cuentaService.create(cuentaEntradaDto);

        // Assert
        assertNull(result);
        verify(cuentaRepository).findByNumeroCuenta("123456");
        verify(clienteRest).obtenerClientePorIdentificacion("1234567890");
    }

    @Test
    void updateShouldReturnUpdatedCuentaWhenValidInput() {
        // Arrange
        CuentaActualizacionDto actualizacionDto = new CuentaActualizacionDto();
        actualizacionDto.setTipoCuenta("Corriente");
        actualizacionDto.setSaldoInicial("2000.00");
        actualizacionDto.setEstado(EstadoEmun.ACTIVO.getDescripcion());

        when(cuentaRepository.findById(anyLong())).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);
        when(cuentaMapper.toCuentaSalidaDto(any(Cuenta.class))).thenReturn(cuentaSalidaDto);
        when(clienteRest.obtenerClientePorId(anyLong()))
                .thenReturn(new ResponseEntity<>(clienteModel, HttpStatus.OK));

        // Act
        CuentaSalidaDto result = cuentaService.update(1L, actualizacionDto);

        // Assert
        assertNotNull(result);
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).save(any(Cuenta.class));
        verify(clienteRest).obtenerClientePorId(1L);
    }

    @Test
    void updateShouldThrowResourceNotFoundExceptionWhenCuentaNotExists() {
        // Arrange
        CuentaActualizacionDto actualizacionDto = new CuentaActualizacionDto();
        when(cuentaRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cuentaService.update(1L, actualizacionDto));
        
        assertTrue(exception.getMessage().contains("No existe la cuenta con ID"));
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    void updateShouldUpdateOnlyProvidedFieldsWhenPartialUpdate() {
        // Arrange
        CuentaActualizacionDto actualizacionDto = new CuentaActualizacionDto();
        actualizacionDto.setTipoCuenta("Corriente");
        // saldoInicial y estado son null

        when(cuentaRepository.findById(anyLong())).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);
        when(cuentaMapper.toCuentaSalidaDto(any(Cuenta.class))).thenReturn(cuentaSalidaDto);
        when(clienteRest.obtenerClientePorId(anyLong()))
                .thenReturn(new ResponseEntity<>(clienteModel, HttpStatus.OK));

        // Act
        CuentaSalidaDto result = cuentaService.update(1L, actualizacionDto);

        // Assert
        assertNotNull(result);
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    void updateShouldNotSetIdentificacionWhenClienteResponseIsNotOk() {
        // Arrange
        CuentaActualizacionDto actualizacionDto = new CuentaActualizacionDto();
        actualizacionDto.setTipoCuenta("Corriente");

        when(cuentaRepository.findById(anyLong())).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);
        when(cuentaMapper.toCuentaSalidaDto(any(Cuenta.class))).thenReturn(cuentaSalidaDto);
        when(clienteRest.obtenerClientePorId(anyLong()))
                .thenReturn(new ResponseEntity<>(HttpStatus.NOT_FOUND));

        // Act
        CuentaSalidaDto result = cuentaService.update(1L, actualizacionDto);

        // Assert
        assertNotNull(result);
        verify(clienteRest).obtenerClientePorId(1L);
    }

    @Test
    void deleteShouldDeleteCuentaWhenExists() {
        // Arrange
        when(cuentaRepository.findById(anyLong())).thenReturn(Optional.of(cuenta));
        doNothing().when(cuentaRepository).deleteById(anyLong());

        // Act
        cuentaService.delete(1L);

        // Assert
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository).deleteById(1L);
    }

    @Test
    void deleteShouldThrowResourceNotFoundExceptionWhenCuentaNotExists() {
        // Arrange
        when(cuentaRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cuentaService.delete(1L));
        
        assertTrue(exception.getMessage().contains("No se puede eliminar la cuenta con id"));
        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    void obtenerCuentasPorClienteShouldReturnListWhenClienteHasCuentas() {
        // Arrange
        List<Cuenta> cuentas = Arrays.asList(cuenta);
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(clienteModel, HttpStatus.OK));
        when(cuentaRepository.findByIdCliente(anyLong())).thenReturn(cuentas);
        when(cuentaMapper.toCuentaSalidaDto(any(Cuenta.class))).thenReturn(cuentaSalidaDto);

        // Act
        List<CuentaSalidaDto> result = cuentaService.obtenerCuentasPorCliente("1234567890");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1234567890", result.get(0).getIdentificacion());
        verify(clienteRest).obtenerClientePorIdentificacion("1234567890");
        verify(cuentaRepository).findByIdCliente(1L);
    }

    @Test
    void obtenerCuentasPorClienteShouldThrowResourceNotFoundExceptionWhenClienteNotFound() {
        // Arrange
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(null, HttpStatus.OK));

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cuentaService.obtenerCuentasPorCliente("1234567890"));
        
        assertTrue(exception.getMessage().contains("No existe el cliente"));
        verify(clienteRest).obtenerClientePorIdentificacion("1234567890");
    }

    @Test
    void obtenerCuentasPorClienteShouldThrowResourceNotFoundExceptionWhenNoCuentasFound() {
        // Arrange
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(clienteModel, HttpStatus.OK));
        when(cuentaRepository.findByIdCliente(anyLong())).thenReturn(new ArrayList<>());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cuentaService.obtenerCuentasPorCliente("1234567890"));
        
        assertTrue(exception.getMessage().contains("No existe cuenta(s)"));
        verify(cuentaRepository).findByIdCliente(1L);
    }

    @Test
    void obtenerCuentasPorClienteShouldReturnEmptyListWhenClienteResponseIsNotOk() {
        // Arrange
        when(clienteRest.obtenerClientePorIdentificacion(anyString()))
                .thenReturn(new ResponseEntity<>(HttpStatus.NOT_FOUND));

        // Act
        List<CuentaSalidaDto> result = cuentaService.obtenerCuentasPorCliente("1234567890");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(clienteRest).obtenerClientePorIdentificacion("1234567890");
    }

    @Test
    void obtenerPorNumeroCuentaShouldReturnCuentaWhenExists() {
        // Arrange
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.of(cuenta));

        // Act
        Optional<Cuenta> result = cuentaService.obtenerPorNumeroCuenta("123456");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("123456", result.get().getNumeroCuenta());
        verify(cuentaRepository).findByNumeroCuenta("123456");
    }

    @Test
    void obtenerPorNumeroCuentaShouldReturnEmptyWhenNotExists() {
        // Arrange
        when(cuentaRepository.findByNumeroCuenta(anyString())).thenReturn(Optional.empty());

        // Act
        Optional<Cuenta> result = cuentaService.obtenerPorNumeroCuenta("123456");

        // Assert
        assertFalse(result.isPresent());
        verify(cuentaRepository).findByNumeroCuenta("123456");
    }
}
