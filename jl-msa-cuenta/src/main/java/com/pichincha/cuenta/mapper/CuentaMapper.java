package com.pichincha.cuenta.mapper;

import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaEntradaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.CuentaSalidaDto;
import com.pichincha.cuenta.model.entity.Cuenta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper para convertir entre DTOs y entidades de Cuenta.
 * MapStruct genera automáticamente la implementación en tiempo de compilación.
 */
@Mapper(componentModel = "spring")
public interface CuentaMapper {

    /**
     * Convierte CuentaEntradaDto (generado por OpenAPI) a CuentaEntradaDto interno.
     * 
     * @param dtoGenerado DTO generado desde OpenAPI
     * @return DTO interno para la capa de servicio
     */
    com.pichincha.cuenta.controller.dto.entrada.CuentaEntradaDto toCuentaEntradaInterno(
            CuentaEntradaDto dtoGenerado);

    /**
     * Convierte la entidad Cuenta a CuentaSalidaDto.
     * 
     * @param cuenta Entidad de dominio
     * @return DTO de salida para la API
     */
    @Mapping(target = "identificacion", ignore = true) // Se obtiene del cliente
    CuentaSalidaDto toCuentaSalidaDto(Cuenta cuenta);
}
