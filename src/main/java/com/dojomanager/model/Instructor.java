package com.dojomanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "instructores")
public class Instructor {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private String nombre;
	private String especialidad;
	private String contacto;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }
	public String getEspecialidad() { return especialidad; }
	public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
	public String getContacto() { return contacto; }
	public void setContacto(String contacto) { this.contacto = contacto; }
}
