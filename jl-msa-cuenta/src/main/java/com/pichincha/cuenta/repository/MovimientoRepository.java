package com.pichincha.cuenta.repository;

import java.util.Date;
import java.util.List;

import com.pichincha.cuenta.controller.dto.ReporteDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.pichincha.cuenta.model.entity.Movimiento;
import org.springframework.data.repository.query.Param;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

	List<Movimiento> findByIdCuenta(Long idCuenta);

	@Modifying
	@Query(value = "DELETE FROM Movimiento m WHERE m.id_movimiento = :idMovimiento", nativeQuery = true)
	void deleteByIdMovimiento(@Param("idMovimiento") Long idMovimiento);

	@Query(value = "SELECT CAST(m.fecha AS DATE) as fecha, '' as cliente, "
		+ " cu.numero_cuenta as numeroCuenta, cu.tipo_cuenta as tipo, "
		+ " m.saldo_anterior as saldoInicial, "
		+ " CASE WHEN LOWER(cu.estado) = 'true' OR LOWER(cu.estado) = 'activo' THEN true ELSE false END as estado, "
		+ " m.valor as movimiento, "
		+ " m.saldo as saldoDisponible "
		+ " FROM movimiento m "
		+ " INNER JOIN cuenta cu ON m.id_cuenta = cu.id_cuenta "
		+ " WHERE cu.id_cliente = :idCliente "
		+ " AND CAST(m.fecha AS DATE) BETWEEN CAST(:fechaInicial AS DATE) AND CAST(:fechaFinal AS DATE) "
		+ " ORDER BY m.fecha ASC", nativeQuery = true)
	List<ReporteDto> obtenerMovimientosPorIdClientePorFechas(@Param("idCliente") Long idCliente, 
		@Param("fechaInicial") Date fechaInicial, 
		@Param("fechaFinal") Date fechaFinal);

}
