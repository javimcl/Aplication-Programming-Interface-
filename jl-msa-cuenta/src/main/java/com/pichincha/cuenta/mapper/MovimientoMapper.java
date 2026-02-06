package com.pichincha.cuenta.mapper;

import com.pichincha.cuenta.controller.dto.ReporteDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.MovimientoEntradaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.MovimientoSalidaDto;
import com.pichincha.cuenta.model.entity.Movimiento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Mapper para convertir entre DTOs y entidades de Movimiento.
 * MapStruct genera automáticamente la implementación en tiempo de compilación.
 */
@Mapper(componentModel = "spring")
public interface MovimientoMapper {

    /**
     * Convierte MovimientoEntradaDto (generado por OpenAPI) a MovimientoEntradaDto interno.
     *
     * @param dtoGenerado DTO generado desde OpenAPI
     * @return DTO interno para la capa de servicio
     */
    com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto toMovimientoEntradaInterno(
            MovimientoEntradaDto dtoGenerado);

    /**
     * Convierte la entidad Movimiento a MovimientoSalidaDto.
     *
     * @param movimiento Entidad de dominio
     * @return DTO de salida para la API
     */
    @Mapping(target = "numeroCuenta", source = "cuenta.numeroCuenta")
    @Mapping(target = "fecha", expression = "java(dateToOffsetDateTime(movimiento.getFecha()))")
    MovimientoSalidaDto toMovimientoSalidaDto(Movimiento movimiento);

    /**
     * Convierte ReporteDto interno a ReporteDto generado por OpenAPI.
     *
     * @param reporteInterno DTO interno del reporte
     * @return DTO de salida para la API
     */
    @Mapping(target = "fecha", expression = "java(dateToLocalDate(reporteInterno.getFecha()))")
    com.pichincha.cuenta.infrastructure.input.adapter.rest.models.ReporteDto toReporteDtoApi(
            ReporteDto reporteInterno);

    /**
     * Convierte Date a OffsetDateTime.
     * Maneja tanto java.util.Date como java.sql.Date.
     */
    default OffsetDateTime dateToOffsetDateTime(Date date) {
        if (date == null) {
            return null;
        }
        // Si es java.sql.Date, convertir primero a java.util.Date
        if (date instanceof java.sql.Date) {
            date = new Date(date.getTime());
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }

    /**
     * Convierte Date a LocalDate.
     * Maneja tanto java.util.Date como java.sql.Date.
     */
    default java.time.LocalDate dateToLocalDate(Date date) {
        if (date == null) {
            return null;
        }
        // Si es java.sql.Date, usar su método toLocalDate()
        if (date instanceof java.sql.Date) {
            return ((java.sql.Date) date).toLocalDate();
        }
        // Si es java.util.Date, convertir a LocalDate
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
