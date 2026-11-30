package com.dojomanager.repository;

import com.dojomanager.model.Alumno;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
	/** Alumnos de todos los grupos de un instructor (el instructor se deriva del grupo). */
	List<Alumno> findByGrupoInstructorIdOrderByNombre(Long instructorId);
	List<Alumno> findByGrupoIdOrderByNombre(Long grupoId);
	List<Alumno> findAllByOrderByNombre();
	long countByGrupoId(Long grupoId);

	/** Alumnos sin grupo + alumnos de cualquier grupo del instructor (candidatos a asignar). */
	@Query("select a from Alumno a left join a.grupo g where g is null or g.instructor.id = :instructorId order by a.nombre")
	List<Alumno> findDisponiblesParaInstructor(@Param("instructorId") Long instructorId);
}
