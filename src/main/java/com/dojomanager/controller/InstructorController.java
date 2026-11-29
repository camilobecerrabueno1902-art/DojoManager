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

	@GetMapping("/alumnos")
	public List<AlumnoDto> alumnos(Authentication auth) {
		return service.listarAlumnos(auth.getName());
	}

	@GetMapping("/clases")
	public List<ClaseDto> clases(Authentication auth) {
		return service.listarClases(auth.getName());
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
