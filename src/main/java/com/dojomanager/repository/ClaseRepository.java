package com.dojomanager.repository;

import com.dojomanager.model.Clase;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaseRepository extends JpaRepository<Clase, Long> {
	List<Clase> findByInstructorIdOrderByFechaDescHoraDesc(Long instructorId);
	List<Clase> findByInstructorIdAndGrupoIdOrderByFechaDescHoraDesc(Long instructorId, Long grupoId);
	List<Clase> findByGrupoId(Long grupoId);
	List<Clase> findByGrupoIdAndFechaGreaterThanEqual(Long grupoId, LocalDate fecha);
	long countByInstructorId(Long instructorId);

	/** Quita al alumno de todas las clases (tabla intermedia inscripciones). */
	@Modifying(flushAutomatically = true)
	@Query(value = "DELETE FROM inscripciones WHERE alumno_id = :alumnoId", nativeQuery = true)
	void eliminarInscripcionesDeAlumno(@Param("alumnoId") Long alumnoId);
}
