package com.pichincha.cliente.mapper;

import com.pichincha.cliente.infrastructure.input.adapter.rest.models.ClienteEntradaDto;
import com.pichincha.cliente.infrastructure.input.adapter.rest.models.ClienteSalidaDto;
import com.pichincha.cliente.model.entity.Cliente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Mapper para convertir entre DTOs y entidades de Cliente.
 * MapStruct genera automáticamente la implementación en tiempo de compilación.
 */
@Mapper(componentModel = "spring")
public interface ClienteMapper {

    /**
     * Convierte ClienteEntradaDto (generado por OpenAPI) a ClienteEntradaDto interno.
     * 
     * @param dtoGenerado DTO generado desde OpenAPI
     * @return DTO interno para la capa de servicio
     */
    @Mapping(target = "genero", source = "genero", qualifiedByName = "mapGenero")
    com.pichincha.cliente.controller.dto.entrada.ClienteEntradaDto toClienteEntradaInterno(
            ClienteEntradaDto dtoGenerado);

    /**
     * Convierte la entidad Cliente a ClienteSalidaDto.
     * 
     * @param cliente Entidad de dominio
     * @return DTO de salida para la API
     */
    ClienteSalidaDto toClienteSalidaDto(Cliente cliente);

    /**
     * Método auxiliar para mapear el enum Genero a String.
     */
    @Named("mapGenero")
    default String mapGenero(ClienteEntradaDto.GeneroEnum genero) {
        return genero != null ? genero.getValue() : null;
    }
}
