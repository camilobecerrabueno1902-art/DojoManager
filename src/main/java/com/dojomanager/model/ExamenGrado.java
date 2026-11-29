package com.dojomanager.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "examenes_grado")
public class ExamenGrado {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(optional = false) @JoinColumn(name = "alumno_id")
	private Alumno alumno;
	@Column(nullable = false)
	private String cinturonAspirado;
	@Column(nullable = false)
	private LocalDate fechaExamen;
	@Enumerated(EnumType.STRING) @Column(nullable = false)
	private ResultadoExamen resultado = ResultadoExamen.PENDIENTE;
	private Double calificacionTecnica;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Alumno getAlumno() { return alumno; }
	public void setAlumno(Alumno alumno) { this.alumno = alumno; }
	public String getCinturonAspirado() { return cinturonAspirado; }
	public void setCinturonAspirado(String c) { this.cinturonAspirado = c; }
	public LocalDate getFechaExamen() { return fechaExamen; }
	public void setFechaExamen(LocalDate f) { this.fechaExamen = f; }
	public ResultadoExamen getResultado() { return resultado; }
	public void setResultado(ResultadoExamen r) { this.resultado = r; }
	public Double getCalificacionTecnica() { return calificacionTecnica; }
	public void setCalificacionTecnica(Double c) { this.calificacionTecnica = c; }
}
