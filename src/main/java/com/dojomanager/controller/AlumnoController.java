package com.dojomanager.controller;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.service.AlumnoService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alumno")
public class AlumnoController {
	private final AlumnoService service;

	public AlumnoController(AlumnoService service) {
		this.service = service;
	}

	@GetMapping("/perfil")
	public PerfilDto perfil(Authentication auth) {
		return service.perfil(auth.getName());
	}

	@GetMapping("/asistencia")
	public AsistenciaResumen asistencia(Authentication auth) {
		return service.asistencia(auth.getName());
	}

	@GetMapping("/examenes")
	public List<ExamenDto> examenes(Authentication auth) {
		return service.examenes(auth.getName());
	}

	@GetMapping("/pagos")
	public List<PagoDto> pagos(Authentication auth) {
		return service.pagos(auth.getName());
	}
}
