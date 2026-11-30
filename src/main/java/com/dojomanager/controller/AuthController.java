package com.dojomanager.controller;

import com.dojomanager.dto.Dtos.LoginRequest;
import com.dojomanager.dto.Dtos.LoginResponse;
import com.dojomanager.model.Usuario;
import com.dojomanager.repository.UsuarioRepository;
import com.dojomanager.security.JwtCookieService;
import com.dojomanager.security.JwtService;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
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
	private final JwtCookieService jwtCookies;

	public AuthController(AuthenticationManager authManager, UsuarioRepository usuarios, JwtService jwtService,
			JwtCookieService jwtCookies) {
		this.authManager = authManager;
		this.usuarios = usuarios;
		this.jwtService = jwtService;
		this.jwtCookies = jwtCookies;
	}

	/**
	 * Valida las credenciales y entrega el JWT en la cookie HttpOnly JWT_TOKEN. El cuerpo JSON mantiene
	 * {token, rol, nombre}: el frontend solo usa el rol para redirigir (el token ya no se guarda en JS).
	 */
	@PostMapping("/login")
	@Transactional(readOnly = true)
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
		authManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
		Usuario u = usuarios.findByUsername(req.username()).orElseThrow();
		String nombre = u.getAlumno() != null ? u.getAlumno().getNombre()
				: u.getInstructor() != null ? u.getInstructor().getNombre() : u.getUsername();
		String token = jwtService.generar(u.getUsername(), u.getRol().name());
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, jwtCookies.crear(token).toString())
				.body(new LoginResponse(token, u.getRol().name(), nombre));
	}

	/** Expira la cookie JWT_TOKEN. El frontend redirige a la URL indicada en "redirect". */
	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout() {
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, jwtCookies.expirada().toString())
				.body(Map.of("redirect", "/login"));
	}
}
