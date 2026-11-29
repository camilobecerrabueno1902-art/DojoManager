package com.dojomanager.repository;

import com.dojomanager.model.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Long> {
	List<Pago> findByAlumnoIdOrderByAnioDescMesDesc(Long alumnoId);
}
