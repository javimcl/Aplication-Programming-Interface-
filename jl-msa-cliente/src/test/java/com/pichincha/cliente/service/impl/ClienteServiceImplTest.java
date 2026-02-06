package com.pichincha.cliente.service.impl;

import com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto;
import com.pichincha.cliente.exception.ClienteException;
import com.pichincha.cliente.exception.ResourceNotFoundException;
import com.pichincha.cliente.model.entity.Cliente;
import com.pichincha.cliente.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private ClienteEntradaDto clienteEntradaDto;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        clienteEntradaDto = new ClienteEntradaDto();
        clienteEntradaDto.setIdentificacion("1234567890");
        clienteEntradaDto.setNombre("Juan Perez");
        clienteEntradaDto.setGenero("Masculino");
        clienteEntradaDto.setEdad(30);
        clienteEntradaDto.setDireccion("Calle 123");
        clienteEntradaDto.setTelefono("0987654321");
        clienteEntradaDto.setContrasena("password123");
        clienteEntradaDto.setEstado("True");

        cliente = Cliente.builder()
                .clienteId(1L)
                .identificacion("1234567890")
                .nombre("Juan Perez")
                .genero("Masculino")
                .edad(30)
                .direccion("Calle 123")
                .telefono("0987654321")
                .contrasena("password123")
                .estado("True")
                .build();
    }

    @Test
    void createShouldReturnClienteWhenValidInput() {
        // Arrange
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        // Act
        Cliente result = clienteService.create(clienteEntradaDto);

        // Assert
        assertNotNull(result);
        assertEquals("1234567890", result.getIdentificacion());
        assertEquals("Juan Perez", result.getNombre());
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void createShouldThrowClienteExceptionWhenClienteAlreadyExists() {
        // Arrange
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.of(cliente));

        // Act & Assert
        ClienteException exception = assertThrows(ClienteException.class,
                () -> clienteService.create(clienteEntradaDto));
        
        assertTrue(exception.getMessage().contains("No es posible crear este cliente porque ya existe"));
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void readShouldReturnListOfClientes() {
        // Arrange
        List<Cliente> clientes = Collections.singletonList(cliente);
        when(clienteRepository.findAll()).thenReturn(clientes);

        // Act
        List<Cliente> result = clienteService.read();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1234567890", result.getFirst().getIdentificacion());
        verify(clienteRepository).findAll();
    }

    @Test
    void readShouldReturnEmptyListWhenNoClientes() {
        // Arrange
        when(clienteRepository.findAll()).thenReturn(List.of());

        // Act
        List<Cliente> result = clienteService.read();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(clienteRepository).findAll();
    }

    @Test
    void updateShouldReturnUpdatedClienteWhenClienteExists() {
        // Arrange
        clienteEntradaDto.setNombre("Juan Perez Updated");
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        // Act
        Cliente result = clienteService.update(clienteEntradaDto);

        // Assert
        assertNotNull(result);
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void updateShouldThrowResourceNotFoundExceptionWhenClienteNotExists() {
        // Arrange
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> clienteService.update(clienteEntradaDto));
        
        assertTrue(exception.getMessage().contains("Cliente no se encuentra registrado"));
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void deleteShouldDeleteClienteWhenExists() {
        // Arrange
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.of(cliente));
        doNothing().when(clienteRepository).deleteById(anyLong());

        // Act
        clienteService.delete("1234567890");

        // Assert
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
        verify(clienteRepository).deleteById(1L);
    }

    @Test
    void deleteShouldThrowResourceNotFoundExceptionWhenClienteNotExists() {
        // Arrange
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> clienteService.delete("1234567890"));
        
        assertTrue(exception.getMessage().contains("No se puede eliminar, cliente no encontrado"));
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
        verify(clienteRepository, never()).deleteById(anyLong());
    }

    @Test
    void obtenerPorIdentificacionShouldReturnClienteWhenExists() {
        // Arrange
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.of(cliente));

        // Act
        Cliente result = clienteService.obtenerPorIdentificacion("1234567890");

        // Assert
        assertNotNull(result);
        assertEquals("1234567890", result.getIdentificacion());
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
    }

    @Test
    void obtenerPorIdentificacionShouldThrowResourceNotFoundExceptionWhenNotExists() {
        // Arrange
        when(clienteRepository.obtenerPorIdentificacion(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> clienteService.obtenerPorIdentificacion("1234567890"));
        
        assertTrue(exception.getMessage().contains("No existe cliente con la identificacion ingresada"));
        verify(clienteRepository).obtenerPorIdentificacion("1234567890");
    }

    @Test
    void obtenerPorIdShouldReturnClienteWhenExists() {
        // Arrange
        when(clienteRepository.findById(anyLong())).thenReturn(Optional.of(cliente));

        // Act
        Cliente result = clienteService.obtenerPorId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getClienteId());
        verify(clienteRepository).findById(1L);
    }

    @Test
    void obtenerPorIdShouldThrowResourceNotFoundExceptionWhenNotExists() {
        // Arrange
        when(clienteRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> clienteService.obtenerPorId(1L));
        
        assertTrue(exception.getMessage().contains("No existe cliente con id ingresado"));
        verify(clienteRepository).findById(1L);
    }
}
