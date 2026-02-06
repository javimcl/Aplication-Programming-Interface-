package com.pichincha.cliente.service.impl;

import com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto;
import com.pichincha.cliente.exception.ClienteException;
import com.pichincha.cliente.exception.ResourceNotFoundException;
import com.pichincha.cliente.model.entity.Cliente;
import com.pichincha.cliente.repository.ClienteRepository;
import com.pichincha.cliente.service.ClienteService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {


    private final ClienteRepository clienteRepository;

    @Transactional
    @Override
    public Cliente create(ClienteEntradaDto clienteEntradaDto) {

        Optional<Cliente> clienteEncontrado = clienteRepository
                .obtenerPorIdentificacion(clienteEntradaDto.getIdentificacion());
        if (clienteEncontrado.isPresent()) {
            throw new ClienteException("No es posible crear este cliente porque ya existe.");
        } else {
            Cliente cliente = Cliente.builder().direccion(clienteEntradaDto.getDireccion())
                    .edad(clienteEntradaDto.getEdad())
                    .genero(clienteEntradaDto.getGenero())
                    .identificacion(clienteEntradaDto.getIdentificacion())
                    .nombre(clienteEntradaDto.getNombre())
                    .telefono(clienteEntradaDto.getTelefono())
                    .contrasena(clienteEntradaDto.getContrasena()).estado(Boolean.TRUE.toString())
                    .build();

            return clienteRepository.save(cliente);
        }
    }

    @Override
    public List<Cliente> read() {
        return clienteRepository.findAll();
    }

    @Transactional
    @Override
    public Cliente update(ClienteEntradaDto clienteEntradaDto) {

        Optional<Cliente> clienteEncontrado = clienteRepository.obtenerPorIdentificacion(
                clienteEntradaDto.getIdentificacion());

        if (clienteEncontrado.isPresent()) {
            Cliente cliente = clienteEncontrado.get();
            cliente.setNombre(clienteEntradaDto.getNombre());
            cliente.setGenero(clienteEntradaDto.getGenero());
            cliente.setEdad(clienteEntradaDto.getEdad());
            cliente.setDireccion(clienteEntradaDto.getDireccion());
            cliente.setTelefono(clienteEntradaDto.getTelefono());
            cliente.setContrasena(clienteEntradaDto.getContrasena());
            cliente.setEstado(clienteEntradaDto.getEstado());
            return clienteRepository.save(cliente);

        } else {
            throw new ResourceNotFoundException("Cliente no se encuentra registrado");
        }

    }

    @Transactional
    @Override
    public void delete(String identificacion) {

        Optional<Cliente> clienteEncontrado = clienteRepository.obtenerPorIdentificacion(
                identificacion);
        if (clienteEncontrado.isEmpty()) {
            throw new ResourceNotFoundException("No se puede eliminar, cliente no encontrado");
        }
        clienteRepository.deleteById(clienteEncontrado.get().getClienteId());


    }

    @Override
    public Cliente obtenerPorIdentificacion(String identificacion) {

        Optional<Cliente> clienteEncontrado = clienteRepository
                .obtenerPorIdentificacion(identificacion);
        if (clienteEncontrado.isEmpty()) {
            throw new ResourceNotFoundException("No existe cliente con la identificacion ingresada");
        }
        return clienteEncontrado.get();

    }

    @Override
    public Cliente obtenerPorId(Long clienteId) {
        Optional<Cliente> clienteEncontrado = clienteRepository
                .findById(clienteId);
        if (clienteEncontrado.isEmpty()) {
            throw new ResourceNotFoundException("No existe cliente con id ingresado");
        }
        return clienteEncontrado.get();
    }
}
