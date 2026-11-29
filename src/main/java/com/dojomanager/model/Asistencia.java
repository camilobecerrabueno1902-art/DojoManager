package com.dojomanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "asistencias", uniqueConstraints = @UniqueConstraint(columnNames = {"alumno_id", "clase_id"}))
public class Asistencia {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(optional = false) @JoinColumn(name = "alumno_id")
	private Alumno alumno;
	@ManyToOne(optional = false) @JoinColumn(name = "clase_id")
	private Clase clase;
	@Enumerated(EnumType.STRING) @Column(nullable = false)
	private EstadoAsistencia estado;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Alumno getAlumno() { return alumno; }
	public void setAlumno(Alumno alumno) { this.alumno = alumno; }
	public Clase getClase() { return clase; }
	public void setClase(Clase clase) { this.clase = clase; }
	public EstadoAsistencia getEstado() { return estado; }
	public void setEstado(EstadoAsistencia estado) { this.estado = estado; }
}
