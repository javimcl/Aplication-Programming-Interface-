package com.pichincha.cuenta.controller.dto;

import java.math.BigDecimal;
import java.util.Date;

public interface ReporteDto {

    Date getFecha();

    String getCliente();

    String getNumeroCuenta();

    String getTipo();

    BigDecimal getSaldoInicial();

    Boolean getEstado();

    BigDecimal getMovimiento();

    BigDecimal getSaldoDisponible();

}
