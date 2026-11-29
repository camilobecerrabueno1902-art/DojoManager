package com.dojomanager.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "alumnos")
public class Alumno {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private String nombre;
	private LocalDate fechaNacimiento;
	@Column(nullable = false)
	private String cinturonActual = "Blanco";
	@ManyToOne @JoinColumn(name = "instructor_id")
	private Instructor instructor;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }
	public LocalDate getFechaNacimiento() { return fechaNacimiento; }
	public void setFechaNacimiento(LocalDate f) { this.fechaNacimiento = f; }
	public String getCinturonActual() { return cinturonActual; }
	public void setCinturonActual(String c) { this.cinturonActual = c; }
	public Instructor getInstructor() { return instructor; }
	public void setInstructor(Instructor instructor) { this.instructor = instructor; }
}
