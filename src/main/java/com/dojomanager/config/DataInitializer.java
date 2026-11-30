package com.dojomanager.config;

import com.dojomanager.model.Rol;
import com.dojomanager.model.Usuario;
import com.dojomanager.repository.AlumnoRepository;
import com.dojomanager.repository.InstructorRepository;
import com.dojomanager.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea los usuarios iniciales (contraseña encriptada con BCrypt) al arrancar la aplicación:
 *  - Si la tabla usuarios está vacía: instructor / instructor123 y alumno1.. / alumno123 (a partir de la BD).
 *  - Siempre que no exista ningún ADMIN: crea el administrador por defecto (admin / admin123),
 *    configurable con app.admin.username y app.admin.password. Funciona también en BD ya existentes.
 */
@Component
public class DataInitializer implements CommandLineRunner {
	private final UsuarioRepository usuarios;
	private final InstructorRepository instructores;
	private final AlumnoRepository alumnos;
	private final PasswordEncoder encoder;
	private final String adminUsername;
	private final String adminPassword;

	public DataInitializer(UsuarioRepository usuarios, InstructorRepository instructores,
			AlumnoRepository alumnos, PasswordEncoder encoder,
			@Value("${app.admin.username:admin}") String adminUsername,
			@Value("${app.admin.password:admin123}") String adminPassword) {
		this.usuarios = usuarios;
		this.instructores = instructores;
		this.alumnos = alumnos;
		this.encoder = encoder;
		this.adminUsername = adminUsername;
		this.adminPassword = adminPassword;
	}

	@Override
	public void run(String... args) {
		if (usuarios.count() == 0) crearUsuariosDePrueba();
		crearAdminPorDefecto();
	}

	private void crearUsuariosDePrueba() {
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

	private void crearAdminPorDefecto() {
		if (usuarios.existsByRol(Rol.ADMIN)) return;
		if (usuarios.existsByUsername(adminUsername)) {
			System.out.println(">>> No se creó el ADMIN por defecto: el usuario '" + adminUsername + "' ya existe con otro rol");
			return;
		}
		Usuario admin = new Usuario();
		admin.setUsername(adminUsername);
		admin.setPassword(encoder.encode(adminPassword));
		admin.setRol(Rol.ADMIN);          // alumno_id = NULL e instructor_id = NULL
		usuarios.save(admin);
		System.out.println(">>> Administrador por defecto creado: " + adminUsername + " (cambie la contraseña)");
	}
}
