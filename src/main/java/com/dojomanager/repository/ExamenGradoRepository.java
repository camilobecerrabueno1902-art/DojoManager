package com.dojomanager.repository;

import com.dojomanager.model.ExamenGrado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamenGradoRepository extends JpaRepository<ExamenGrado, Long> {
	List<ExamenGrado> findByAlumnoInstructorIdOrderByFechaExamenDesc(Long instructorId);
	List<ExamenGrado> findByAlumnoIdOrderByFechaExamenDesc(Long alumnoId);
}
