package com.pichincha.cuenta.service.impl;

import com.pichincha.cuenta.clients.ClienteClientRest;
import com.pichincha.cuenta.controller.dto.ReporteDto;
import com.pichincha.cuenta.controller.dto.ReporteDtoImpl;
import com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto;
import com.pichincha.cuenta.enumeration.TipoMovimientoEnum;
import com.pichincha.cuenta.exception.CuentaException;
import com.pichincha.cuenta.model.ClienteModel;
import com.pichincha.cuenta.model.entity.Cuenta;
import com.pichincha.cuenta.model.entity.Movimiento;
import com.pichincha.cuenta.repository.CuentaRepository;
import com.pichincha.cuenta.repository.MovimientoRepository;
import com.pichincha.cuenta.service.CuentaService;
import com.pichincha.cuenta.service.MovimientoService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class MovimientoServiceImpl implements MovimientoService {


    private final MovimientoRepository movimientoRepository;


    private final CuentaRepository cuentaRepository;


    private final CuentaService cuentaService;


    private final ClienteClientRest clienteRest;

    @Override
    @Transactional
    public Movimiento create(MovimientoEntradaDto movimientoEntradaDto) {

        Optional<Cuenta> cuenta = cuentaService.obtenerPorNumeroCuenta(
                movimientoEntradaDto.getNumeroCuenta());
        if (cuenta.isEmpty()) {
            throw new CuentaException("La cuenta no existe con el número de cuenta ingresado.");
        }

        BigDecimal saldo;
        BigDecimal valorMovimiento;

        if (TipoMovimientoEnum.CREDITO.getDescripcion()
                .equalsIgnoreCase(movimientoEntradaDto.getTipoMovimiento())) {
            valorMovimiento = BigDecimal.valueOf(Math.abs(movimientoEntradaDto.getValor()));
            saldo = credito(cuenta.get().getSaldoInicial(), valorMovimiento);
        } else if (TipoMovimientoEnum.DEBITO.getDescripcion()
                .equalsIgnoreCase(movimientoEntradaDto.getTipoMovimiento())) {
            valorMovimiento = BigDecimal.valueOf(-Math.abs(movimientoEntradaDto.getValor()));
            saldo = debito(cuenta.get().getSaldoInicial(),
                    BigDecimal.valueOf(Math.abs(movimientoEntradaDto.getValor())));
        } else {
            throw new CuentaException("Tipo de movimiento inválido");
        }

        Movimiento movimiento = Movimiento.builder().cuenta(cuenta.get())
                .idCuenta(cuenta.get().getIdCuenta())
                .valor(valorMovimiento)
                .saldo(saldo).saldoAnterior(cuenta.get().getSaldoInicial())
                .tipoMovimiento(movimientoEntradaDto.getTipoMovimiento()).fecha(new Date())
                .build();
        //Actualizamos el saldo en al cuenta.
        cuenta.get().setSaldoInicial(movimiento.getSaldo());
        cuentaRepository.save(cuenta.get());
        return movimientoRepository.save(movimiento);
    }

    private BigDecimal debito(BigDecimal saldoInicial, BigDecimal monto) {
        if (saldoInicial.compareTo(BigDecimal.ZERO) == 0) {
            throw new CuentaException("Saldo no disponible");
        }
        BigDecimal nuevoSaldo = saldoInicial.subtract(monto);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new CuentaException("Saldo no disponible");
        }
        return nuevoSaldo;
    }

    private BigDecimal credito(BigDecimal saldoInicial, BigDecimal monto) {
        return saldoInicial = saldoInicial.add(monto);
    }

    @Override
    public List<Movimiento> obtenerPorNumeroCuenta(String numeroCuenta) {

        Optional<Cuenta> cuenta = cuentaRepository.findByNumeroCuenta(
                numeroCuenta);
        if (cuenta.isEmpty()) {
            throw new CuentaException("La cuenta no existe con el número de cuenta ingresado.");
        }
        return movimientoRepository.findByIdCuenta(cuenta.get().getIdCuenta());

    }

    @Override
    @Transactional
    public Movimiento update(MovimientoEntradaDto movimientoEntradaDto) {

        Optional<Cuenta> cuenta = cuentaService.obtenerPorNumeroCuenta(
                movimientoEntradaDto.getNumeroCuenta());
        if (cuenta.isEmpty()) {
            throw new CuentaException("La cuenta no existe con el número de cuenta ingresado.");
        }

        List<Movimiento> movimientoList = obtenerPorNumeroCuenta(
                movimientoEntradaDto.getNumeroCuenta());
        if (movimientoList.isEmpty()) {
            throw new CuentaException(
                    "No existen movimientos a mostrar para el numero de cuenta ingresado.");
        }
        // Ordena la lista de movimientos por fecha (de más antiguo a más reciente)
        Collections.sort(movimientoList, Comparator.comparing(Movimiento::getFecha));

        // Obtiene el último movimiento (el más reciente)
        Movimiento movimiento = movimientoList.get(movimientoList.size() - 1);

        BigDecimal saldo = new BigDecimal(0);
        if (TipoMovimientoEnum.CREDITO.getDescripcion()
                .equalsIgnoreCase(movimientoEntradaDto.getTipoMovimiento())) {
            saldo = credito(cuenta.get().getSaldoInicial(),
                    BigDecimal.valueOf(movimientoEntradaDto.getValor()));
        } else if (TipoMovimientoEnum.DEBITO.getDescripcion()
                .equalsIgnoreCase(movimientoEntradaDto.getTipoMovimiento())) {
            saldo = debito(cuenta.get().getSaldoInicial(),
                    BigDecimal.valueOf(movimientoEntradaDto.getValor()));

        }

        movimiento.setTipoMovimiento(movimientoEntradaDto.getTipoMovimiento());
        movimiento.setValor(BigDecimal.valueOf(Math.abs(movimientoEntradaDto.getValor())));
        movimiento.setSaldo(saldo);
        movimiento.setFecha(new Date());

        //Actualizamos el saldo en la cuenta.
        cuenta.get().setSaldoInicial(movimiento.getSaldo());
        cuentaRepository.save(cuenta.get());
        return movimientoRepository.save(movimiento);

    }

    @Override
    @Transactional
    public void deleteByIdMovimiento(Long id) {

        Optional<Movimiento> movimiento = movimientoRepository.findById(id);
        if (movimiento.isEmpty()) {
            throw new CuentaException(
                    "No se puede eliminar el registro con id: " + id + " no existe.");
        }
        movimientoRepository.deleteByIdMovimiento(movimiento.get().getIdMovimiento());

    }

    public List<ReporteDto> generarReporte(String identificacion, String fecha) {

        if (ObjectUtils.isEmpty(fecha)) {
            throw new CuentaException("Fechas Obligatorias.");
        }
        String[] fechas = fecha.split(",");
        if (fechas.length != 2) {
            throw new CuentaException(
                    "Coloque dos fechas con formato yyyyMMdd separadas como coma (.)");
        }

        // Obtener información del cliente
        ResponseEntity<ClienteModel> clienteResponse = clienteRest.obtenerClientePorIdentificacion(identificacion);
        if (clienteResponse.getStatusCode() != HttpStatus.OK || clienteResponse.getBody() == null) {
            throw new CuentaException("Cliente no encontrado con identificación: " + identificacion);
        }

        ClienteModel cliente = clienteResponse.getBody();
        Long idCliente = cliente.getClienteId();

        // Validar formato de fechas al inicio
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        formatter.setLenient(false);
        Date fechaInicial;
        Date fechaFinal;

        try {
            fechaInicial = formatter.parse(fechas[0]);
            fechaFinal = formatter.parse(fechas[1]);
        } catch (ParseException e) {
            throw new CuentaException("Formato de fecha inválido. Use el formato yyyy-MM-dd");
        }

        List<ReporteDto> lista = movimientoRepository.obtenerMovimientosPorIdClientePorFechas(
                idCliente, fechaInicial, fechaFinal);
        if (ObjectUtils.isEmpty(lista)) {
            throw new CuentaException("No se encuentra datos con los parametros indicados.");
        }
        return lista;


    }

    @Override
    public List<ReporteDto> generarReportePorRangoFechas(String identificacion, String fechaInicio, String fechaFin) {

        if (ObjectUtils.isEmpty(fechaInicio) || ObjectUtils.isEmpty(fechaFin)) {
            throw new CuentaException("Fechas de inicio y fin son obligatorias.");
        }

        // Validar formato de fechas al inicio
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        formatter.setLenient(false);
        Date fechaInicial;
        Date fechaFinal;

        try {
            fechaInicial = formatter.parse(fechaInicio);
            fechaFinal = formatter.parse(fechaFin);
        } catch (ParseException e) {
            throw new CuentaException("Formato de fecha inválido. Use el formato yyyy-MM-dd");
        }

        if (fechaInicial.after(fechaFinal)) {
            throw new CuentaException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }

        // Obtener información del cliente
        ResponseEntity<ClienteModel> clienteResponse = clienteRest.obtenerClientePorIdentificacion(identificacion);
        if (clienteResponse.getStatusCode() != HttpStatus.OK || clienteResponse.getBody() == null) {
            throw new CuentaException("Cliente no encontrado con identificación: " + identificacion);
        }

        ClienteModel cliente = clienteResponse.getBody();
        Long idCliente = cliente.getClienteId();
        String nombreCliente = cliente.getNombre();

        List<ReporteDto> lista = movimientoRepository.obtenerMovimientosPorIdClientePorFechas(
                idCliente, fechaInicial, fechaFinal);

        if (ObjectUtils.isEmpty(lista)) {
            throw new CuentaException("No se encuentran movimientos para los parámetros indicados.");
        }

        // Enriquecer con el nombre del cliente
        return lista.stream()
                .map(reporte -> ReporteDtoImpl.builder()
                        .fecha(reporte.getFecha())
                        .cliente(nombreCliente)
                        .numeroCuenta(reporte.getNumeroCuenta())
                        .tipo(reporte.getTipo())
                        .saldoInicial(reporte.getSaldoInicial())
                        .estado(reporte.getEstado())
                        .movimiento(reporte.getMovimiento())
                        .saldoDisponible(reporte.getSaldoDisponible())
                        .build())
                .collect(Collectors.toList());


    }
}
