package com.dojomanager.repository;

import com.dojomanager.model.ExamenGrado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamenGradoRepository extends JpaRepository<ExamenGrado, Long> {
	/** Exámenes de los alumnos que pertenecen a algún grupo del instructor. */
	List<ExamenGrado> findByAlumnoGrupoInstructorIdOrderByFechaExamenDesc(Long instructorId);
	List<ExamenGrado> findByAlumnoIdOrderByFechaExamenDesc(Long alumnoId);
	void deleteByAlumnoId(Long alumnoId);
}
