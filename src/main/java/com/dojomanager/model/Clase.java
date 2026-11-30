package com.dojomanager.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "clases")
public class Clase {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private LocalDate fecha;
	@Column(nullable = false)
	private LocalTime hora;
	private String temaEntrenamiento;
	@ManyToOne(optional = false) @JoinColumn(name = "instructor_id")
	private Instructor instructor;
	/** Opcional: si es null la clase es general (todos los grupos del instructor). */
	@ManyToOne @JoinColumn(name = "grupo_id")
	private Grupo grupo;
	@ManyToMany
	@JoinTable(name = "inscripciones",
		joinColumns = @JoinColumn(name = "clase_id"),
		inverseJoinColumns = @JoinColumn(name = "alumno_id"))
	private Set<Alumno> alumnos = new HashSet<>();

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public LocalDate getFecha() { return fecha; }
	public void setFecha(LocalDate fecha) { this.fecha = fecha; }
	public LocalTime getHora() { return hora; }
	public void setHora(LocalTime hora) { this.hora = hora; }
	public String getTemaEntrenamiento() { return temaEntrenamiento; }
	public void setTemaEntrenamiento(String t) { this.temaEntrenamiento = t; }
	public Instructor getInstructor() { return instructor; }
	public void setInstructor(Instructor instructor) { this.instructor = instructor; }
	public Grupo getGrupo() { return grupo; }
	public void setGrupo(Grupo grupo) { this.grupo = grupo; }
	public Set<Alumno> getAlumnos() { return alumnos; }
	public void setAlumnos(Set<Alumno> alumnos) { this.alumnos = alumnos; }
}
