package com.dojomanager.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "pagos")
public class Pago {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(optional = false) @JoinColumn(name = "alumno_id")
	private Alumno alumno;
	private int mes;
	private int anio;
	private BigDecimal monto;
	private LocalDate fechaVencimiento;
	/** AL_DIA, PENDIENTE (si ya pasó la fecha de vencimiento se muestra como VENCIDA) */
	@Column(nullable = false)
	private String estado = "PENDIENTE";

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Alumno getAlumno() { return alumno; }
	public void setAlumno(Alumno alumno) { this.alumno = alumno; }
	public int getMes() { return mes; }
	public void setMes(int mes) { this.mes = mes; }
	public int getAnio() { return anio; }
	public void setAnio(int anio) { this.anio = anio; }
	public BigDecimal getMonto() { return monto; }
	public void setMonto(BigDecimal monto) { this.monto = monto; }
	public LocalDate getFechaVencimiento() { return fechaVencimiento; }
	public void setFechaVencimiento(LocalDate f) { this.fechaVencimiento = f; }
	/** Estado que se muestra: si sigue pendiente y ya pasó la fecha de vencimiento, es VENCIDA. */
	public String estadoVisible(LocalDate hoy) {
		if (!"AL_DIA".equals(estado) && fechaVencimiento != null && fechaVencimiento.isBefore(hoy)) return "VENCIDA";
		return estado;
	}
	public String getEstado() { return estado; }
	public void setEstado(String estado) { this.estado = estado; }
}
