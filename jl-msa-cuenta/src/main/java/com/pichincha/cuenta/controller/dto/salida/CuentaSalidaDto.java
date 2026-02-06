package com.pichincha.cuenta.controller.dto.salida;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CuentaSalidaDto {

    private Long idCuenta;
    private String identificacion;
    private String tipoCuenta;
    private double saldoInicial;
    private String estado;
    private Long idCliente;
    private String numeroCuenta;

}
