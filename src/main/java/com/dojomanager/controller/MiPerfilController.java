package com.dojomanager.controller;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.service.AlumnoService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** GET/PUT /api/alumnos/mi-perfil: el alumno autenticado ve y edita solo sus propios datos personales. */
@RestController
@RequestMapping("/api/alumnos/mi-perfil")
public class MiPerfilController {
	private final AlumnoService service;

	public MiPerfilController(AlumnoService service) {
		this.service = service;
	}

	@GetMapping
	public MiPerfilDto ver(Authentication auth) {
		return service.miPerfil(auth.getName());
	}

	@PutMapping
	public MiPerfilDto actualizar(Authentication auth, @RequestBody MiPerfilRequest req) {
		return service.actualizarMiPerfil(auth.getName(), req);
	}
}
