package com.dojomanager.repository;

import com.dojomanager.model.Grupo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {
	List<Grupo> findByInstructorIdOrderByNombre(Long instructorId);
	List<Grupo> findAllByOrderByNombre();
	long countByInstructorId(Long instructorId);
}
