package com.dojomanager.controller;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.service.InstructorService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/instructor")
public class InstructorController {
	private final InstructorService service;

	public InstructorController(InstructorService service) {
		this.service = service;
	}

	// ---- Grupos (solo los del instructor autenticado) ----
	@GetMapping("/grupos")
	public List<GrupoDto> grupos(Authentication auth) {
		return service.listarGrupos(auth.getName());
	}

	@PostMapping("/grupos")
	public GrupoDto crearGrupo(Authentication auth, @RequestBody GrupoRequest req) {
		return service.crearGrupo(auth.getName(), req);
	}

	@PutMapping("/grupos/{id}")
	public GrupoDto actualizarGrupo(Authentication auth, @PathVariable Long id, @RequestBody GrupoRequest req) {
		return service.actualizarGrupo(auth.getName(), id, req);
	}

	@DeleteMapping("/grupos/{id}")
	public ResponseEntity<Void> eliminarGrupo(Authentication auth, @PathVariable Long id) {
		service.eliminarGrupo(auth.getName(), id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/grupos/{id}/alumnos")
	public List<AlumnoDto> alumnosDeGrupo(Authentication auth, @PathVariable Long id) {
		return service.alumnosDeGrupo(auth.getName(), id);
	}

	/** Asigna alumnos ya registrados a un grupo propio: {"alumnoId":1} o {"alumnoIds":[1,2]}. */
	@PostMapping("/grupos/{id}/alumnos")
	public List<AlumnoDto> asignarAlumnos(Authentication auth, @PathVariable Long id, @RequestBody AsignarAlumnosRequest req) {
		return service.asignarAlumnos(auth.getName(), id, req);
	}

	@GetMapping("/alumnos-disponibles")
	public List<AlumnoDisponibleDto> alumnosDisponibles(Authentication auth) {
		return service.alumnosDisponibles(auth.getName());
	}

	// ---- Pagos de mis alumnos: SOLO LECTURA (no hay POST/PUT/DELETE; la gestión es de /api/admin/pagos) ----
	@GetMapping("/alumnos/{alumnoId}/pagos")
	public List<PagoDto> pagosDeAlumno(Authentication auth, @PathVariable Long alumnoId) {
		return service.pagosDeAlumno(auth.getName(), alumnoId);
	}

	@GetMapping("/pagos")
	public List<PagoAlumnoDto> pagos(Authentication auth, @RequestParam(required = false) Long grupoId) {
		return service.pagosDeMisAlumnos(auth.getName(), grupoId);
	}

	// ---- Alumnos / clases (filtro opcional ?grupoId=) ----
	@GetMapping("/alumnos")
	public List<AlumnoDto> alumnos(Authentication auth, @RequestParam(required = false) Long grupoId) {
		return service.listarAlumnos(auth.getName(), grupoId);
	}

	@GetMapping("/clases")
	public List<ClaseDto> clases(Authentication auth, @RequestParam(required = false) Long grupoId) {
		return service.listarClases(auth.getName(), grupoId);
	}

	@PostMapping("/clases")
	public ClaseDto crearClase(Authentication auth, @RequestBody ClaseRequest req) {
		return service.crearClase(auth.getName(), req);
	}

	@GetMapping("/clases/{id}/asistencia")
	public List<AsistenciaItem> asistencia(Authentication auth, @PathVariable Long id) {
		return service.asistenciaDeClase(auth.getName(), id);
	}

	@PostMapping("/clases/{id}/asistencia")
	public ResponseEntity<Void> registrarAsistencia(Authentication auth, @PathVariable Long id,
			@RequestBody List<AsistenciaRequest> items) {
		service.registrarAsistencia(auth.getName(), id, items);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/examenes")
	public List<ExamenDto> examenes(Authentication auth) {
		return service.listarExamenes(auth.getName());
	}

	@PostMapping("/examenes")
	public List<ExamenDto> programar(Authentication auth, @RequestBody ExamenRequest req) {
		return service.programarExamen(auth.getName(), req);
	}

	@PutMapping("/examenes/{id}/resultado")
	public ExamenDto resultado(Authentication auth, @PathVariable Long id, @RequestBody ResultadoRequest req) {
		return service.registrarResultado(auth.getName(), id, req);
	}
}
