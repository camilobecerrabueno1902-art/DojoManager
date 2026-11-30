package com.dojomanager.repository;

import com.dojomanager.model.Rol;
import com.dojomanager.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
	Optional<Usuario> findByUsername(String username);
	Optional<Usuario> findByAlumnoId(Long alumnoId);
	Optional<Usuario> findByInstructorId(Long instructorId);
	boolean existsByUsername(String username);
	boolean existsByRol(Rol rol);
}
