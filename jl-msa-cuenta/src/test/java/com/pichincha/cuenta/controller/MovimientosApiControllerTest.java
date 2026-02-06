package com.pichincha.cuenta.controller;

import com.pichincha.cuenta.controller.dto.ReporteDto;
import com.pichincha.cuenta.exception.CuentaException;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.MovimientoEntradaDto;
import com.pichincha.cuenta.infrastructure.input.adapter.rest.models.MovimientoSalidaDto;
import com.pichincha.cuenta.mapper.MovimientoMapper;
import com.pichincha.cuenta.model.entity.Movimiento;
import com.pichincha.cuenta.service.MovimientoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientosApiControllerTest {

    @Mock
    private MovimientoService movimientoService;

    @Mock
    private MovimientoMapper movimientoMapper;

    @InjectMocks
    private MovimientosApiController movimientosApiController;

    private MovimientoEntradaDto movimientoEntradaDto;
    private com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto movimientoEntradaDtoInterno;
    private Movimiento movimiento;
    private MovimientoSalidaDto movimientoSalidaDto;
    private ReporteDto reporteDto;
    private com.pichincha.cuenta.infrastructure.input.adapter.rest.models.ReporteDto reporteDtoApi;

    @BeforeEach
    void setUp() {
        movimientoEntradaDto = new MovimientoEntradaDto();
        movimientoEntradaDto.setNumeroCuenta("123456");
        movimientoEntradaDto.setTipoMovimiento("Credito");
        movimientoEntradaDto.setValor("100.00");

        movimientoEntradaDtoInterno = new com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto();
        movimientoEntradaDtoInterno.setNumeroCuenta("123456");
        movimientoEntradaDtoInterno.setTipoMovimiento("Credito");
        movimientoEntradaDtoInterno.setValor(100.0);

        movimiento = Movimiento.builder()
                .idMovimiento(1L)
                .idCuenta(1L)
                .tipoMovimiento("Credito")
                .valor(new BigDecimal("100.00"))
                .saldo(new BigDecimal("1100.00"))
                .saldoAnterior(new BigDecimal("1000.00"))
                .fecha(new Date())
                .build();

        movimientoSalidaDto = new MovimientoSalidaDto();
        movimientoSalidaDto.setIdMovimiento(1L);
        movimientoSalidaDto.setNumeroCuenta("123456");
        movimientoSalidaDto.setTipoMovimiento("Credito");
        movimientoSalidaDto.setValor(100.0);
        movimientoSalidaDto.setSaldo(1100.0);

        reporteDto = new ReporteDto() {
            @Override
            public Date getFecha() {
                return new Date();
            }

            @Override
            public String getCliente() {
                return "Juan Perez";
            }

            @Override
            public String getNumeroCuenta() {
                return "123456";
            }

            @Override
            public String getTipo() {
                return "Ahorros";
            }

            @Override
            public BigDecimal getSaldoInicial() {
                return new BigDecimal("1000.00");
            }

            @Override
            public Boolean getEstado() {
                return true;
            }

            @Override
            public BigDecimal getMovimiento() {
                return new BigDecimal("100.00");
            }

            @Override
            public BigDecimal getSaldoDisponible() {
                return new BigDecimal("1100.00");
            }
        };

        reporteDtoApi = new com.pichincha.cuenta.infrastructure.input.adapter.rest.models.ReporteDto();
        reporteDtoApi.setCliente("Juan Perez");
        reporteDtoApi.setNumeroCuenta("123456");
    }

    @Test
    void crearMovimientoShouldReturnCreatedWhenValidInput() throws CuentaException {
        // Arrange
        when(movimientoMapper.toMovimientoEntradaInterno(any(MovimientoEntradaDto.class)))
                .thenReturn(movimientoEntradaDtoInterno);
        when(movimientoService.create(any(com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto.class)))
                .thenReturn(movimiento);
        when(movimientoMapper.toMovimientoSalidaDto(any(Movimiento.class)))
                .thenReturn(movimientoSalidaDto);

        // Act
        ResponseEntity<MovimientoSalidaDto> response = movimientosApiController.crearMovimiento(movimientoEntradaDto);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("123456", response.getBody().getNumeroCuenta());
        assertEquals("Credito", response.getBody().getTipoMovimiento());
        verify(movimientoMapper).toMovimientoEntradaInterno(any(MovimientoEntradaDto.class));
        verify(movimientoService).create(any(com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto.class));
        verify(movimientoMapper).toMovimientoSalidaDto(any(Movimiento.class));
    }

    @Test
    void actualizarMovimientoShouldReturnOkWhenValidInput() throws CuentaException {
        // Arrange
        when(movimientoMapper.toMovimientoEntradaInterno(any(MovimientoEntradaDto.class)))
                .thenReturn(movimientoEntradaDtoInterno);
        when(movimientoService.update(any(com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto.class)))
                .thenReturn(movimiento);
        when(movimientoMapper.toMovimientoSalidaDto(any(Movimiento.class)))
                .thenReturn(movimientoSalidaDto);

        // Act
        ResponseEntity<MovimientoSalidaDto> response = movimientosApiController.actualizarMovimiento(movimientoEntradaDto);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("123456", response.getBody().getNumeroCuenta());
        verify(movimientoMapper).toMovimientoEntradaInterno(any(MovimientoEntradaDto.class));
        verify(movimientoService).update(any(com.pichincha.cuenta.controller.dto.entrada.MovimientoEntradaDto.class));
        verify(movimientoMapper).toMovimientoSalidaDto(any(Movimiento.class));
    }

    @Test
    void obtenerMovimientosPorCuentaShouldReturnOkWithListWhenMovimientosExist() throws CuentaException {
        // Arrange
        List<Movimiento> movimientos = Collections.singletonList(movimiento);
        when(movimientoService.obtenerPorNumeroCuenta(anyString())).thenReturn(movimientos);
        when(movimientoMapper.toMovimientoSalidaDto(any(Movimiento.class)))
                .thenReturn(movimientoSalidaDto);

        // Act
        ResponseEntity<List<MovimientoSalidaDto>> response =
                movimientosApiController.obtenerMovimientosPorCuenta("123456");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("123456", response.getBody().getFirst().getNumeroCuenta());
        verify(movimientoService).obtenerPorNumeroCuenta("123456");
        verify(movimientoMapper).toMovimientoSalidaDto(any(Movimiento.class));
    }

    @Test
    void obtenerMovimientosPorCuentaShouldReturnEmptyListWhenNoMovimientos() throws CuentaException {
        // Arrange
        when(movimientoService.obtenerPorNumeroCuenta(anyString())).thenReturn(List.of());

        // Act
        ResponseEntity<List<MovimientoSalidaDto>> response =
                movimientosApiController.obtenerMovimientosPorCuenta("123456");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(movimientoService).obtenerPorNumeroCuenta("123456");
        verify(movimientoMapper, never()).toMovimientoSalidaDto(any(Movimiento.class));
    }

    @Test
    void eliminarMovimientoShouldReturnNoContentWhenMovimientoExists() throws CuentaException {
        // Arrange
        doNothing().when(movimientoService).deleteByIdMovimiento(anyLong());

        // Act
        ResponseEntity<Void> response = movimientosApiController.eliminarMovimiento(1L);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(movimientoService).deleteByIdMovimiento(1L);
    }

    @Test
    void generarReporteShouldReturnOkWithListWhenValidDates() throws CuentaException {
        // Arrange
        LocalDate fechaInicio = LocalDate.of(2024, 1, 1);
        LocalDate fechaFin = LocalDate.of(2024, 1, 31);
        List<ReporteDto> reportes = Collections.singletonList(reporteDto);

        when(movimientoService.generarReportePorRangoFechas(anyString(), anyString(), anyString()))
                .thenReturn(reportes);
        when(movimientoMapper.toReporteDtoApi(any(ReporteDto.class)))
                .thenReturn(reporteDtoApi);

        // Act
        ResponseEntity<List<com.pichincha.cuenta.infrastructure.input.adapter.rest.models.ReporteDto>> response =
                movimientosApiController.generarReporte("1234567890", fechaInicio, fechaFin);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Juan Perez", response.getBody().getFirst().getCliente());
        verify(movimientoService).generarReportePorRangoFechas("1234567890", "2024-01-01", "2024-01-31");
        verify(movimientoMapper).toReporteDtoApi(any(ReporteDto.class));
    }

    @Test
    void generarReporteShouldReturnEmptyListWhenNoData() throws CuentaException {
        // Arrange
        LocalDate fechaInicio = LocalDate.of(2024, 1, 1);
        LocalDate fechaFin = LocalDate.of(2024, 1, 31);

        when(movimientoService.generarReportePorRangoFechas(anyString(), anyString(), anyString()))
                .thenReturn(List.of());

        // Act
        ResponseEntity<List<com.pichincha.cuenta.infrastructure.input.adapter.rest.models.ReporteDto>> response =
                movimientosApiController.generarReporte("1234567890", fechaInicio, fechaFin);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(movimientoService).generarReportePorRangoFechas("1234567890", "2024-01-01", "2024-01-31");
        verify(movimientoMapper, never()).toReporteDtoApi(any(ReporteDto.class));
    }
}
