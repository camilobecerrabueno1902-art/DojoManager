package com.dojomanager.service;

import com.dojomanager.model.Alumno;
import com.dojomanager.model.Clase;
import com.dojomanager.model.Grupo;
import com.dojomanager.repository.ClaseRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/** Lógica de negocio compartida (AdminService e InstructorService) para cambiar a un alumno de grupo. */
@Component
public class AsignacionGrupoService {
	private final ClaseRepository clases;

	public AsignacionGrupoService(ClaseRepository clases) {
		this.clases = clases;
	}

	static boolean mismoGrupo(Grupo x, Grupo y) {
		return (x == null && y == null) || (x != null && y != null && x.getId().equals(y.getId()));
	}

	/** Asigna el alumno al grupo destino y sincroniza sus inscripciones a clases futuras. */
	public void asignar(Alumno a, Grupo destino) {
		Grupo anterior = a.getGrupo();
		a.setGrupo(destino);
		sincronizarInscripciones(a, anterior, destino);
	}

	/**
	 * Al cambiar de grupo, el alumno sale de las clases futuras (desde hoy) de su grupo anterior
	 * y entra a las de su nuevo grupo, para que aparezca en la lista de asistencia correcta.
	 * Las clases pasadas y su asistencia no se tocan.
	 */
	public void sincronizarInscripciones(Alumno a, Grupo anterior, Grupo nuevo) {
		if (mismoGrupo(anterior, nuevo)) return;
		LocalDate hoy = LocalDate.now();
		if (anterior != null) {
			for (Clase c : clases.findByGrupoIdAndFechaGreaterThanEqual(anterior.getId(), hoy))
				c.getAlumnos().removeIf(x -> x.getId().equals(a.getId()));
		}
		if (nuevo != null) {
			for (Clase c : clases.findByGrupoIdAndFechaGreaterThanEqual(nuevo.getId(), hoy))
				if (c.getAlumnos().stream().noneMatch(x -> x.getId().equals(a.getId()))) c.getAlumnos().add(a);
		}
	}
}
