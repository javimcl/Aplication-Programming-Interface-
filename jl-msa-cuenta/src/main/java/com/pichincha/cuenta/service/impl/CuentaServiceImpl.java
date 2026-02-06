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
import com.pichincha.cuenta.service.CuentaService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CuentaServiceImpl implements CuentaService {


    private final CuentaRepository cuentaRepository;
    private final ClienteClientRest clienteRest;
    private final CuentaMapper cuentaMapper;

    @Transactional
    @Override
    public CuentaSalidaDto create(CuentaEntradaDto cuentaEntradaDto) {

        // Validar si la cuenta ya existe
        Optional<Cuenta> cuentaExistente = cuentaRepository.findByNumeroCuenta(
                cuentaEntradaDto.getNumeroCuenta());
        if (cuentaExistente.isPresent()) {
            throw new ConflictException(
                    "Ya existe una cuenta con el número: " + cuentaEntradaDto.getNumeroCuenta());
        }

        ResponseEntity<ClienteModel> response = clienteRest.obtenerClientePorIdentificacion(
                cuentaEntradaDto.getIdentificacion());

        if (response.getStatusCode() == HttpStatus.OK) {
            ClienteModel clienteEncontrado = response.getBody();

            if (ObjectUtils.isEmpty(clienteEncontrado)) {
                throw new ResourceNotFoundException(
                        "Cliente no encontrado, primero debe ser creado.");
            }

            if (EstadoEmun.INACTIVO.getDescripcion()
                    .equals(clienteEncontrado.getEstado())) {
                throw new ResourceNotFoundException("Cliente encontrado con estado inactivo.");
            }

            Cuenta cuenta = Cuenta.builder()
                    .estado(EstadoEmun.ACTIVO.getDescripcion())
                    .numeroCuenta(cuentaEntradaDto.getNumeroCuenta())
                    .saldoInicial(new BigDecimal(cuentaEntradaDto.getSaldoInicial()))
                    .tipoCuenta(cuentaEntradaDto.getTipoCuenta())
                    .idCliente(clienteEncontrado.getClienteId())
                    .build();
            Cuenta cuentaGuardada = cuentaRepository.save(cuenta);
            
            CuentaSalidaDto cuentaSalida = cuentaMapper.toCuentaSalidaDto(cuentaGuardada);
            cuentaSalida.setIdentificacion(cuentaEntradaDto.getIdentificacion());
            return cuentaSalida;
        }

        return null;
    }

    @Transactional
    @Override
    public CuentaSalidaDto update(Long idCuenta, CuentaActualizacionDto cuentaActualizacionDto) {
        Optional<Cuenta> cuentaOpt = cuentaRepository.findById(idCuenta);
        if (cuentaOpt.isEmpty()) {
            throw new ResourceNotFoundException("No existe la cuenta con ID: " + idCuenta);
        }
        
        Cuenta cuenta = cuentaOpt.get();
        
        // Actualizar solo los campos que vienen en el DTO (no nulos)
        if (cuentaActualizacionDto.getTipoCuenta() != null) {
            cuenta.setTipoCuenta(cuentaActualizacionDto.getTipoCuenta());
        }
        if (cuentaActualizacionDto.getSaldoInicial() != null) {
            cuenta.setSaldoInicial(new BigDecimal(cuentaActualizacionDto.getSaldoInicial()));
        }
        if (cuentaActualizacionDto.getEstado() != null) {
            cuenta.setEstado(cuentaActualizacionDto.getEstado());
        }
        
        Cuenta cuentaActualizada = cuentaRepository.save(cuenta);
        
        CuentaSalidaDto response = cuentaMapper.toCuentaSalidaDto(cuentaActualizada);
        
        ResponseEntity<ClienteModel> clienteResponse = clienteRest.obtenerClientePorId(cuentaActualizada.getIdCliente());
        if (clienteResponse.getStatusCode() == HttpStatus.OK && clienteResponse.getBody() != null) {
            response.setIdentificacion(clienteResponse.getBody().getIdentificacion());
        }
        
        return response;
    }

    @Transactional
    @Override
    public void delete(Long id) {

        Optional<Cuenta> cuenta = cuentaRepository.findById(id);
        if (cuenta.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No se puede eliminar la cuenta con id: " + id + " no existe.");
        }
        cuentaRepository.deleteById(cuenta.get().getIdCuenta());

    }

    @Override
    public List<CuentaSalidaDto> obtenerCuentasPorCliente(String identificacion) {

        ResponseEntity<ClienteModel> response = clienteRest.obtenerClientePorIdentificacion(
                identificacion);

        if (response.getStatusCode() == HttpStatus.OK) {
            ClienteModel clienteEncontrado = response.getBody();

            if (ObjectUtils.isEmpty(clienteEncontrado)) {
                throw new ResourceNotFoundException(
                        "No existe el cliente, favor registrarlo primero y luego crear la cuenta para obtener información.");
            }

            List<Cuenta> listaCuenta = cuentaRepository.findByIdCliente(
                    clienteEncontrado.getClienteId());
            if (ObjectUtils.isEmpty(listaCuenta)) {
                throw new ResourceNotFoundException(
                        "No existe cuenta(s) para el número de identificación ingresado."
                                + clienteEncontrado.getIdentificacion());
            }
            
            return listaCuenta.stream()
                    .map(cuenta -> {
                        CuentaSalidaDto dto = cuentaMapper.toCuentaSalidaDto(cuenta);
                        dto.setIdentificacion(identificacion);
                        return dto;
                    })
                    .collect(java.util.stream.Collectors.toList());
        }

        return new ArrayList<>();
    }

    @Override
    public Optional<Cuenta> obtenerPorNumeroCuenta(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta);
    }
}
