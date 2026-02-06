package com.pichincha.cliente.controller;

import com.pichincha.cliente.infrastructure.input.adapter.rest.ClientesApi;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.ClienteEntradaDto;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.ClienteSalidaDto;
import com.pichincha.cliente.mapper.ClienteMapper;
import com.pichincha.cliente.model.entity.Cliente;
import com.pichincha.cliente.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Implementación de la API de Clientes generada desde OpenAPI.
 * Esta clase implementa la interfaz ClientesApi que fue generada automáticamente.
 */
@RestController
@RequiredArgsConstructor
public class ClientesApiController implements ClientesApi {


    private final ClienteService service;


    private final ClienteMapper clienteMapper;

    @Override
    public ResponseEntity<ClienteSalidaDto> crearCliente(ClienteEntradaDto clienteEntradaDto) {
        com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto clienteInterno =
                clienteMapper.toClienteEntradaInterno(clienteEntradaDto);

        Cliente clienteCreado = service.create(clienteInterno);
        ClienteSalidaDto response = clienteMapper.toClienteSalidaDto(clienteCreado);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<ClienteSalidaDto> actualizarCliente(ClienteEntradaDto clienteEntradaDto) {
        com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto clienteInterno =
                clienteMapper.toClienteEntradaInterno(clienteEntradaDto);

        Cliente clienteActualizado = service.update(clienteInterno);
        ClienteSalidaDto response = clienteMapper.toClienteSalidaDto(clienteActualizado);

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<ClienteSalidaDto>> obtenerTodosClientes() {
        List<Cliente> clientes = service.read();
        List<ClienteSalidaDto> response = clientes.stream()
                .map(clienteMapper::toClienteSalidaDto)
                .toList();

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<ClienteSalidaDto> obtenerClientePorId(Long clienteId) {

        ClienteSalidaDto response = clienteMapper.toClienteSalidaDto(service.obtenerPorId(clienteId));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<ClienteSalidaDto> obtenerClientePorIdentificacion(String identificacion) {
        ClienteSalidaDto response = clienteMapper.toClienteSalidaDto(service.obtenerPorIdentificacion(identificacion));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> eliminarCliente(String identificacion) {
        service.delete(identificacion);
        return ResponseEntity.noContent().build();
    }

}
