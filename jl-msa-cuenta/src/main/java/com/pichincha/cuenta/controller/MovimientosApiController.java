package com.pichincha.cuenta.controller;

import com.pichincha.cuenta.controller.dto.ReporteDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.MovimientosApi;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.EstadoCuentaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.MovimientoEntradaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.MovimientoSalidaDto;
import com.pichincha.cuenta.mapper.MovimientoMapper;
import com.pichincha.cuenta.model.entity.Movimiento;
import com.pichincha.cuenta.service.MovimientoService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Implementación de la API de Movimientos generada desde OpenAPI.
 * Esta clase implementa la interfaz MovimientosApi que fue generada automáticamente.
 */
@RestController
@RequiredArgsConstructor
public class MovimientosApiController implements MovimientosApi {

    private final MovimientoService service;
    private final MovimientoMapper movimientoMapper;

    @Override
    public ResponseEntity<MovimientoSalidaDto> crearMovimiento(MovimientoEntradaDto movimientoEntradaDto) {
        com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto movimientoInterno = 
            movimientoMapper.toMovimientoEntradaInterno(movimientoEntradaDto);
        
        Movimiento movimiento = service.create(movimientoInterno);
        MovimientoSalidaDto response = movimientoMapper.toMovimientoSalidaDto(movimiento);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<MovimientoSalidaDto> actualizarMovimiento(MovimientoEntradaDto movimientoEntradaDto) {
        com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto movimientoInterno = 
            movimientoMapper.toMovimientoEntradaInterno(movimientoEntradaDto);
        
        Movimiento movimiento = service.update(movimientoInterno);
        MovimientoSalidaDto response = movimientoMapper.toMovimientoSalidaDto(movimiento);
        
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<List<MovimientoSalidaDto>> obtenerMovimientosPorCuenta(String numeroCuenta) {
        List<Movimiento> movimientos = service.obtenerPorNumeroCuenta(numeroCuenta);
        List<MovimientoSalidaDto> response = movimientos.stream()
                .map(movimientoMapper::toMovimientoSalidaDto)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> eliminarMovimiento(Long id) {
        service.deleteByIdMovimiento(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<List<com.pichincha.cuenta.infrastructure.input.adapter.rest.models.ReporteDto>> generarReporte(
            String identificacion, 
            LocalDate fechaInicio, 
            LocalDate fechaFin) {
        
        List<ReporteDto> reporte = service.generarReportePorRangoFechas(
                identificacion, 
                fechaInicio.toString(), 
                fechaFin.toString());
        
        List<com.pichincha.cuenta.infrastructure.input.adapter.rest.models.ReporteDto> response = reporte.stream()
                .map(movimientoMapper::toReporteDtoApi)
                .toList();
        
        return ResponseEntity.ok(response);
    }

}
