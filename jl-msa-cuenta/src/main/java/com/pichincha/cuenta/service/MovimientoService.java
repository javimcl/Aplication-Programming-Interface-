package com.pichincha.cuenta.service;

import com.pichincha.cuenta.controller.dto.ReporteDto;
import com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto;
import com.pichincha.cuenta.model.entity.Movimiento;

import java.util.List;

public interface MovimientoService {

    Movimiento create(MovimientoEntradaDto movimientoEntradaDto);

    List<Movimiento> obtenerPorNumeroCuenta(String numeroCuenta);

    Movimiento update(MovimientoEntradaDto movimientoEntradaDto);

    void deleteByIdMovimiento(Long id);

    List<ReporteDto> generarReporte(String identififcacion, String fecha);


    List<ReporteDto> generarReportePorRangoFechas(String identificacion, String fechaInicio, String fechaFin);

}
