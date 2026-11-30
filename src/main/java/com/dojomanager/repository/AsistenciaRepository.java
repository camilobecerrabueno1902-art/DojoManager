package com.dojomanager.repository;

import com.dojomanager.model.Asistencia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
	List<Asistencia> findByClaseId(Long claseId);
	List<Asistencia> findByAlumnoIdOrderByClaseFechaDesc(Long alumnoId);
	void deleteByAlumnoId(Long alumnoId);
}
