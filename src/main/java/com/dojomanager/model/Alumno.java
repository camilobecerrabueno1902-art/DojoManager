package com.dojomanager.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "alumnos")
public class Alumno {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 100)
	private String nombre;
	private LocalDate fechaNacimiento;
	@Column(length = 30)
	private String telefono;
	@Column(length = 150)
	private String direccion;
	@Column(length = 120)
	private String contactoEmergencia;
	@Column(nullable = false)
	private String cinturonActual = "Blanco";
	@ManyToOne @JoinColumn(name = "grupo_id")
	private Grupo grupo;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }
	public LocalDate getFechaNacimiento() { return fechaNacimiento; }
	public void setFechaNacimiento(LocalDate f) { this.fechaNacimiento = f; }
	public String getTelefono() { return telefono; }
	public void setTelefono(String telefono) { this.telefono = telefono; }
	public String getDireccion() { return direccion; }
	public void setDireccion(String direccion) { this.direccion = direccion; }
	public String getContactoEmergencia() { return contactoEmergencia; }
	public void setContactoEmergencia(String c) { this.contactoEmergencia = c; }
	public String getCinturonActual() { return cinturonActual; }
	public void setCinturonActual(String c) { this.cinturonActual = c; }
	public Grupo getGrupo() { return grupo; }
	public void setGrupo(Grupo grupo) { this.grupo = grupo; }

	/** El instructor de un alumno se deriva de su grupo (no es una columna). */
	public Instructor getInstructor() { return grupo == null ? null : grupo.getInstructor(); }
}
