package com.dojomanager.model;

import jakarta.persistence.*;

/** Grupo de entrenamiento. Un instructor puede tener varios; cada alumno pertenece a uno. */
@Entity
@Table(name = "grupos")
public class Grupo {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 100)
	private String nombre;
	@Column(length = 100)
	private String horario;
	@Column(length = 255)
	private String descripcion;
	@ManyToOne(optional = false) @JoinColumn(name = "instructor_id")
	private Instructor instructor;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }
	public String getHorario() { return horario; }
	public void setHorario(String horario) { this.horario = horario; }
	public String getDescripcion() { return descripcion; }
	public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
	public Instructor getInstructor() { return instructor; }
	public void setInstructor(Instructor instructor) { this.instructor = instructor; }
}
