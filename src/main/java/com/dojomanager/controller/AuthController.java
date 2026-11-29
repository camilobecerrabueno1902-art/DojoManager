package com.dojomanager.controller;

import com.dojomanager.dto.Dtos.LoginRequest;
import com.dojomanager.dto.Dtos.LoginResponse;
import com.dojomanager.model.Usuario;
import com.dojomanager.repository.UsuarioRepository;
import com.dojomanager.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthenticationManager authManager;
	private final UsuarioRepository usuarios;
	private final JwtService jwtService;

	public AuthController(AuthenticationManager authManager, UsuarioRepository usuarios, JwtService jwtService) {
		this.authManager = authManager;
		this.usuarios = usuarios;
		this.jwtService = jwtService;
	}

	@PostMapping("/login")
	@Transactional(readOnly = true)
	public LoginResponse login(@RequestBody LoginRequest req) {
		authManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
		Usuario u = usuarios.findByUsername(req.username()).orElseThrow();
		String nombre = u.getAlumno() != null ? u.getAlumno().getNombre()
				: u.getInstructor() != null ? u.getInstructor().getNombre() : u.getUsername();
		return new LoginResponse(jwtService.generar(u.getUsername(), u.getRol().name()), u.getRol().name(), nombre);
	}
}
