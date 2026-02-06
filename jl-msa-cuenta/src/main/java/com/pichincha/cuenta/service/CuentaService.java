package com.pichincha.cuenta.service;

import com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaActualizacionDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaSalidaDto;
import com.pichincha.cuenta.model.entity.Cuenta;

import java.util.List;
import java.util.Optional;

public interface CuentaService {

    CuentaSalidaDto create(CuentaEntradaDto cuentaEntradaDto);

    CuentaSalidaDto update(Long idCuenta, CuentaActualizacionDto cuentaActualizacionDto);

    void delete(Long id);

    List<CuentaSalidaDto> obtenerCuentasPorCliente(String identificacion);

    Optional<Cuenta> obtenerPorNumeroCuenta(String numeroCuenta);

}
