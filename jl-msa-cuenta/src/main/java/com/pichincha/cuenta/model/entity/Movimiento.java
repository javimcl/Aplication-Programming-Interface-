package com.pichincha.cuenta.model.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;

import com.fasterxml.jackson.annotation.JsonIgnore;

@JsonInclude(Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamicUpdate
@Entity
public class Movimiento implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idMovimiento;

	@NotNull
	@Temporal(TemporalType.TIMESTAMP)
	private Date fecha;

	private BigDecimal saldo;

	@NotBlank
	@Column(name = "tipo_movimiento")
	private String tipoMovimiento;

	@NotNull
	private BigDecimal valor;

	@Column(name = "saldo_anterior")
	private BigDecimal saldoAnterior;

	@NotNull
	@Column(name = "id_cuenta")
	private Long idCuenta;

	@Transient
	private List<Cuenta> cuentaList;

	// bi-directional many-to-one association to Cuenta
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_cuenta", insertable = false, updatable = false)
	@JsonIgnore
	private Cuenta cuenta;



}
