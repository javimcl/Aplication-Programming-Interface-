package com.pichincha.cliente.controller;

import com.pichincha.cliente.exception.ResourceNotFoundException;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.ClienteEntradaDto;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.ClienteSalidaDto;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.ClienteEntradaDto.GeneroEnum;
import com.pichincha.cliente.mapper.ClienteMapper;
import com.pichincha.cliente.model.entity.Cliente;
import com.pichincha.cliente.service.ClienteService;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientesApiControllerTest {

    @Mock
    private ClienteService clienteService;

    @Mock
    private ClienteMapper clienteMapper;

    @InjectMocks
    private ClientesApiController clientesApiController;

    private ClienteEntradaDto clienteEntradaDto;
    private com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto clienteEntradaDtoInterno;
    private Cliente cliente;
    private ClienteSalidaDto clienteSalidaDto;

    @BeforeEach
    void setUp() {
        clienteEntradaDto = new ClienteEntradaDto();
        clienteEntradaDto.setIdentificacion("1234567890");
        clienteEntradaDto.setNombre("Juan Perez");
        clienteEntradaDto.setGenero(GeneroEnum.MASCULINO);
        clienteEntradaDto.setEdad(30);
        clienteEntradaDto.setDireccion("Calle 123");
        clienteEntradaDto.setTelefono("0987654321");
        clienteEntradaDto.setContrasena("password123");
        clienteEntradaDto.setEstado("True");

        clienteEntradaDtoInterno = new com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto();
        clienteEntradaDtoInterno.setIdentificacion("1234567890");
        clienteEntradaDtoInterno.setNombre("Juan Perez");
        clienteEntradaDtoInterno.setGenero("Masculino");
        clienteEntradaDtoInterno.setEdad(30);
        clienteEntradaDtoInterno.setDireccion("Calle 123");
        clienteEntradaDtoInterno.setTelefono("0987654321");
        clienteEntradaDtoInterno.setContrasena("password123");
        clienteEntradaDtoInterno.setEstado("True");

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

        clienteSalidaDto = new ClienteSalidaDto();
        clienteSalidaDto.setClienteId(1L);
        clienteSalidaDto.setIdentificacion("1234567890");
        clienteSalidaDto.setNombre("Juan Perez");
        clienteSalidaDto.setGenero("Masculino");
        clienteSalidaDto.setEdad(30);
        clienteSalidaDto.setDireccion("Calle 123");
        clienteSalidaDto.setTelefono("0987654321");
        clienteSalidaDto.setEstado("True");
    }

    @Test
    void crearClienteShouldReturnCreatedWhenValidInput() {
        // Arrange
        when(clienteMapper.toClienteEntradaInterno(any(ClienteEntradaDto.class)))
                .thenReturn(clienteEntradaDtoInterno);
        when(clienteService.create(any(com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto.class)))
                .thenReturn(cliente);
        when(clienteMapper.toClienteSalidaDto(any(Cliente.class))).thenReturn(clienteSalidaDto);

        // Act
        ResponseEntity<ClienteSalidaDto> response = clientesApiController.crearCliente(clienteEntradaDto);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("1234567890", response.getBody().getIdentificacion());
        verify(clienteMapper).toClienteEntradaInterno(any(ClienteEntradaDto.class));
        verify(clienteService).create(any(com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto.class));
        verify(clienteMapper).toClienteSalidaDto(any(Cliente.class));
    }

    @Test
    void actualizarClienteShouldReturnOkWhenValidInput() {
        // Arrange
        when(clienteMapper.toClienteEntradaInterno(any(ClienteEntradaDto.class)))
                .thenReturn(clienteEntradaDtoInterno);
        when(clienteService.update(any(com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto.class)))
                .thenReturn(cliente);
        when(clienteMapper.toClienteSalidaDto(any(Cliente.class))).thenReturn(clienteSalidaDto);

        // Act
        ResponseEntity<ClienteSalidaDto> response = clientesApiController.actualizarCliente(clienteEntradaDto);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("1234567890", response.getBody().getIdentificacion());
        verify(clienteMapper).toClienteEntradaInterno(any(ClienteEntradaDto.class));
        verify(clienteService).update(any(com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto.class));
        verify(clienteMapper).toClienteSalidaDto(any(Cliente.class));
    }

    @Test
    void obtenerTodosClientesShouldReturnOkWithListWhenClientesExist() {
        // Arrange
        List<Cliente> clientes = Arrays.asList(cliente);
        when(clienteService.read()).thenReturn(clientes);
        when(clienteMapper.toClienteSalidaDto(any(Cliente.class))).thenReturn(clienteSalidaDto);

        // Act
        ResponseEntity<List<ClienteSalidaDto>> response = clientesApiController.obtenerTodosClientes();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("1234567890", response.getBody().get(0).getIdentificacion());
        verify(clienteService).read();
        verify(clienteMapper).toClienteSalidaDto(any(Cliente.class));
    }

    @Test
    void obtenerClientePorIdShouldReturnOkWhenClienteExists() {
        // Arrange
        when(clienteService.obtenerPorId(anyLong())).thenReturn(cliente);
        when(clienteMapper.toClienteSalidaDto(any(Cliente.class))).thenReturn(clienteSalidaDto);

        // Act
        ResponseEntity<ClienteSalidaDto> response = clientesApiController.obtenerClientePorId(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getClienteId());
        verify(clienteService).obtenerPorId(1L);
        verify(clienteMapper).toClienteSalidaDto(any(Cliente.class));
    }

    @Test
    void obtenerClientePorIdShouldThrowResourceNotFoundExceptionWhenClienteNotExists() {
        // Arrange
        when(clienteService.obtenerPorId(anyLong()))
                .thenThrow(new ResourceNotFoundException("No existe cliente con id ingresado"));

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> clientesApiController.obtenerClientePorId(1L));
        
        assertTrue(exception.getMessage().contains("No existe cliente con id ingresado"));
        verify(clienteService).obtenerPorId(1L);
        verify(clienteMapper, never()).toClienteSalidaDto(any(Cliente.class));
    }

    @Test
    void obtenerClientePorIdentificacionShouldReturnOkWhenClienteExists() {
        // Arrange
        when(clienteService.obtenerPorIdentificacion(anyString())).thenReturn(cliente);
        when(clienteMapper.toClienteSalidaDto(any(Cliente.class))).thenReturn(clienteSalidaDto);

        // Act
        ResponseEntity<ClienteSalidaDto> response = clientesApiController.obtenerClientePorIdentificacion("1234567890");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("1234567890", response.getBody().getIdentificacion());
        verify(clienteService).obtenerPorIdentificacion("1234567890");
        verify(clienteMapper).toClienteSalidaDto(any(Cliente.class));
    }

    @Test
    void obtenerClientePorIdentificacionShouldThrowResourceNotFoundExceptionWhenClienteNotExists() {
        // Arrange
        when(clienteService.obtenerPorIdentificacion(anyString()))
                .thenThrow(new ResourceNotFoundException("No existe cliente con la identificacion ingresada"));

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> clientesApiController.obtenerClientePorIdentificacion("1234567890"));
        
        assertTrue(exception.getMessage().contains("No existe cliente con la identificacion ingresada"));
        verify(clienteService).obtenerPorIdentificacion("1234567890");
        verify(clienteMapper, never()).toClienteSalidaDto(any(Cliente.class));
    }

    @Test
    void eliminarClienteShouldReturnNoContentWhenClienteExists() {
        // Arrange
        doNothing().when(clienteService).delete(anyString());

        // Act
        ResponseEntity<Void> response = clientesApiController.eliminarCliente("1234567890");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(clienteService).delete("1234567890");
    }
}
