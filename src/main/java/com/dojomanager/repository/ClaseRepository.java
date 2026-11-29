package com.dojomanager.repository;

import com.dojomanager.model.Clase;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaseRepository extends JpaRepository<Clase, Long> {
	List<Clase> findByInstructorIdOrderByFechaDescHoraDesc(Long instructorId);
}
