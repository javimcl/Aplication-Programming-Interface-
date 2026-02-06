package com.pichincha.cuenta.controller;

import com.pichincha.cuenta.infrastructure.input.adapter.rest.CuentasApi;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaActualizacionDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaEntradaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaSalidaDto;
import com.pichincha.cuenta.mapper.CuentaMapper;
import com.pichincha.cuenta.service.CuentaService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implementación de la API de Cuentas generada desde OpenAPI.
 * Esta clase implementa la interfaz CuentasApi que fue generada automáticamente.
 */
@RestController
@RequiredArgsConstructor
public class CuentasApiController implements CuentasApi {

    private final CuentaService service;
    private final CuentaMapper cuentaMapper;

    @Override
    public ResponseEntity<CuentaSalidaDto> crearCuenta(CuentaEntradaDto cuentaEntradaDto) {
        com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto cuentaInterna =
                cuentaMapper.toCuentaEntradaInterno(cuentaEntradaDto);

        CuentaSalidaDto response = service.create(cuentaInterna);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<CuentaSalidaDto> actualizarCuenta(Long idCuenta, CuentaActualizacionDto cuentaActualizacionDto) {
        CuentaSalidaDto response = service.update(idCuenta, cuentaActualizacionDto);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<CuentaSalidaDto>> obtenerCuentasPorCliente(String identificacion) {
        List<CuentaSalidaDto> response = service.obtenerCuentasPorCliente(identificacion);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> eliminarCuenta(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
