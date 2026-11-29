package com.dojomanager.repository;

import com.dojomanager.model.Alumno;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
	List<Alumno> findByInstructorIdOrderByNombre(Long instructorId);
}
