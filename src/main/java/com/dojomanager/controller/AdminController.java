package com.dojomanager.controller;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.service.AdminService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Panel de administración. Doble protección: regla en SecurityConfig + @PreAuthorize. */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
	private final AdminService service;

	public AdminController(AdminService service) {
		this.service = service;
	}

	// ---------- Instructores (+ cuenta de usuario) ----------
	@GetMapping("/instructores")
	public List<InstructorAdminDto> instructores() {
		return service.listarInstructores();
	}

	@PostMapping("/instructores")
	public InstructorAdminDto crearInstructor(@RequestBody InstructorAdminRequest req) {
		return service.crearInstructor(req);
	}

	@PutMapping("/instructores/{id}")
	public InstructorAdminDto actualizarInstructor(@PathVariable Long id, @RequestBody InstructorAdminRequest req) {
		return service.actualizarInstructor(id, req);
	}

	@DeleteMapping("/instructores/{id}")
	public ResponseEntity<Void> eliminarInstructor(@PathVariable Long id) {
		service.eliminarInstructor(id);
		return ResponseEntity.noContent().build();
	}

	// ---------- Alumnos (+ cuenta de usuario, grupo y cinturón) ----------
	@GetMapping("/alumnos")
	public List<AlumnoAdminDto> alumnos(@RequestParam(required = false) Long grupoId) {
		return service.listarAlumnos(grupoId);
	}

	@PostMapping("/alumnos")
	public AlumnoAdminDto crearAlumno(@RequestBody AlumnoAdminRequest req) {
		return service.crearAlumno(req);
	}

	@PutMapping("/alumnos/{id}")
	public AlumnoAdminDto actualizarAlumno(@PathVariable Long id, @RequestBody AlumnoAdminRequest req) {
		return service.actualizarAlumno(id, req);
	}

	@DeleteMapping("/alumnos/{id}")
	public ResponseEntity<Void> eliminarAlumno(@PathVariable Long id) {
		service.eliminarAlumno(id);
		return ResponseEntity.noContent().build();
	}

	// ---------- Grupos ----------
	@GetMapping("/grupos")
	public List<GrupoDto> grupos() {
		return service.listarGrupos();
	}

	@PostMapping("/grupos")
	public GrupoDto crearGrupo(@RequestBody GrupoAdminRequest req) {
		return service.crearGrupo(req);
	}

	@PutMapping("/grupos/{id}")
	public GrupoDto actualizarGrupo(@PathVariable Long id, @RequestBody GrupoAdminRequest req) {
		return service.actualizarGrupo(id, req);
	}

	@DeleteMapping("/grupos/{id}")
	public ResponseEntity<Void> eliminarGrupo(@PathVariable Long id) {
		service.eliminarGrupo(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/grupos/{id}/alumnos")
	public List<AlumnoAdminDto> alumnosDeGrupo(@PathVariable Long id) {
		return service.alumnosDeGrupo(id);
	}

	/** Mueve los alumnos indicados al grupo {id}. */
	@PostMapping("/grupos/{id}/mover-alumnos")
	public List<AlumnoAdminDto> moverAlumnos(@PathVariable Long id, @RequestBody MoverAlumnosRequest req) {
		return service.moverAlumnos(id, req);
	}

	// ---------- Pagos / mensualidades (solo ADMIN: crear, editar, cambiar estado, eliminar) ----------
	@GetMapping("/pagos")
	public List<PagoAlumnoDto> pagos(@RequestParam(required = false) Long alumnoId) {
		return service.listarPagos(alumnoId);
	}

	@PostMapping("/pagos")
	public PagoAlumnoDto crearPago(@RequestBody PagoAdminRequest req) {
		return service.crearPago(req);
	}

	@PutMapping("/pagos/{id}")
	public PagoAlumnoDto actualizarPago(@PathVariable Long id, @RequestBody PagoAdminRequest req) {
		return service.actualizarPago(id, req);
	}

	@PatchMapping("/pagos/{id}/estado")
	public PagoAlumnoDto cambiarEstadoPago(@PathVariable Long id, @RequestBody PagoEstadoRequest req) {
		return service.cambiarEstadoPago(id, req);
	}

	@DeleteMapping("/pagos/{id}")
	public ResponseEntity<Void> eliminarPago(@PathVariable Long id) {
		service.eliminarPago(id);
		return ResponseEntity.noContent().build();
	}
}
