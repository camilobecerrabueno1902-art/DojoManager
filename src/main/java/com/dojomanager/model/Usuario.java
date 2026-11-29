package com.dojomanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, unique = true, length = 50)
	private String username;
	@Column(nullable = false)
	private String password;
	@Enumerated(EnumType.STRING) @Column(nullable = false)
	private Rol rol;
	@ManyToOne @JoinColumn(name = "alumno_id")
	private Alumno alumno;
	@ManyToOne @JoinColumn(name = "instructor_id")
	private Instructor instructor;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
	public Rol getRol() { return rol; }
	public void setRol(Rol rol) { this.rol = rol; }
	public Alumno getAlumno() { return alumno; }
	public void setAlumno(Alumno alumno) { this.alumno = alumno; }
	public Instructor getInstructor() { return instructor; }
	public void setInstructor(Instructor instructor) { this.instructor = instructor; }
}
