package com.dojomanager.config;

import com.dojomanager.model.Rol;
import com.dojomanager.model.Usuario;
import com.dojomanager.repository.AlumnoRepository;
import com.dojomanager.repository.InstructorRepository;
import com.dojomanager.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea los usuarios de prueba (con contraseña encriptada con BCrypt) la primera vez que
 * se ejecuta la aplicación, a partir de los instructores y alumnos que haya en la BD.
 *   instructor / instructor123   |   alumno1 / alumno123, alumno2 / alumno123, ...
 */
@Component
public class DataInitializer implements CommandLineRunner {
	private final UsuarioRepository usuarios;
	private final InstructorRepository instructores;
	private final AlumnoRepository alumnos;
	private final PasswordEncoder encoder;

	public DataInitializer(UsuarioRepository usuarios, InstructorRepository instructores,
			AlumnoRepository alumnos, PasswordEncoder encoder) {
		this.usuarios = usuarios;
		this.instructores = instructores;
		this.alumnos = alumnos;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		if (usuarios.count() > 0) return;
		instructores.findAll().forEach(i -> {
			Usuario u = new Usuario();
			u.setUsername(i.getId() == 1 ? "instructor" : "instructor" + i.getId());
			u.setPassword(encoder.encode("instructor123"));
			u.setRol(Rol.INSTRUCTOR);
			u.setInstructor(i);
			usuarios.save(u);
		});
		alumnos.findAll().forEach(a -> {
			Usuario u = new Usuario();
			u.setUsername("alumno" + a.getId());
			u.setPassword(encoder.encode("alumno123"));
			u.setRol(Rol.ALUMNO);
			u.setAlumno(a);
			usuarios.save(u);
		});
		System.out.println(">>> Usuarios de prueba creados: instructor/instructor123, alumno1/alumno123 ...");
	}
}
