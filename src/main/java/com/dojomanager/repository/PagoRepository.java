package com.dojomanager.repository;

import com.dojomanager.model.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {
	List<Pago> findByAlumnoIdOrderByAnioDescMesDesc(Long alumnoId);
	List<Pago> findByAlumnoGrupoInstructorIdOrderByAnioDescMesDesc(Long instructorId);
	List<Pago> findByAlumnoGrupoIdOrderByAnioDescMesDesc(Long grupoId);
	List<Pago> findAllByOrderByAnioDescMesDesc();
	boolean existsByAlumnoIdAndMesAndAnio(Long alumnoId, int mes, int anio);
	boolean existsByAlumnoIdAndMesAndAnioAndIdNot(Long alumnoId, int mes, int anio, Long id);
	void deleteByAlumnoId(Long alumnoId);
}
