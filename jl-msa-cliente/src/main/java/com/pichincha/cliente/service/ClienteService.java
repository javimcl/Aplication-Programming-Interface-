package com.pichincha.cliente.service;

import java.util.List;
import java.util.Optional;
import com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto;
import com.pichincha.cliente.exception.ClienteException;
import com.pichincha.cliente.model.entity.Cliente;

public interface ClienteService {

    Cliente create(ClienteEntradaDto clienteEntradaDto);

    List<Cliente> read();

    Cliente update(ClienteEntradaDto clienteEntradaDto);

    void delete(String identificacion);

    Cliente obtenerPorIdentificacion(String identificacion);

    Cliente obtenerPorId(Long clienteId);

}
