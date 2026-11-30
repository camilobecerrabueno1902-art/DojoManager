package com.dojomanager.controller;

import com.dojomanager.model.Usuario;
import com.dojomanager.repository.UsuarioRepository;
import java.util.Set;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Vistas Thymeleaf. El acceso por rol lo aplica SecurityConfig (/alumno/**, /instructor/**, /admin/**);
 * los datos de las páginas siguen viniendo de los @RestController de /api/** vía fetch.
 */
@Controller
@Transactional(readOnly = true)
public class WebController {
	private final UsuarioRepository usuarios;

	public WebController(UsuarioRepository usuarios) {
		this.usuarios = usuarios;
	}

	/** Login; si ya hay sesión válida se redirige al panel del rol. */
	@GetMapping({ "/", "/login" })
	public String login(Authentication auth) {
		String panel = panelPorRol(auth);
		return panel != null ? "redirect:" + panel : "login";
	}

	@GetMapping("/alumno")
	public String alumno(Model model, Authentication auth) {
		cargarUsuario(model, auth);
		return "alumno";
	}

	@GetMapping("/instructor")
	public String instructor(Model model, Authentication auth) {
		cargarUsuario(model, auth);
		return "instructor";
	}

	@GetMapping("/admin")
	public String admin(Model model, Authentication auth) {
		cargarUsuario(model, auth);
		return "admin";
	}

	// URLs antiguas (favoritos de la v3) -> rutas nuevas
	@GetMapping({ "/index.html", "/login.html" })
	public String loginAntiguo() { return "redirect:/login"; }

	@GetMapping("/alumno.html")
	public String alumnoAntiguo() { return "redirect:/alumno"; }

	@GetMapping("/instructor.html")
	public String instructorAntiguo() { return "redirect:/instructor"; }

	@GetMapping("/admin.html")
	public String adminAntiguo() { return "redirect:/admin"; }

	/** nombre, username y rol del usuario autenticado, para pintarlos desde el servidor. */
	private void cargarUsuario(Model model, Authentication auth) {
		String username = auth.getName();
		String rol = rolDe(auth);
		String nombre = username;
		Usuario u = usuarios.findByUsername(username).orElse(null);
		if (u != null) {
			rol = u.getRol().name();
			nombre = u.getAlumno() != null ? u.getAlumno().getNombre()
					: u.getInstructor() != null ? u.getInstructor().getNombre() : u.getUsername();
		}
		model.addAttribute("nombre", nombre);
		model.addAttribute("username", username);
		model.addAttribute("rol", rol);
	}

	/** Ruta del panel según el rol, o null si no hay un usuario autenticado. */
	private static String panelPorRol(Authentication auth) {
		if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) return null;
		return switch (rolDe(auth)) {
			case "ADMIN" -> "/admin";
			case "INSTRUCTOR" -> "/instructor";
			case "ALUMNO" -> "/alumno";
			default -> null;
		};
	}

	private static String rolDe(Authentication auth) {
		Set<String> roles = AuthorityUtils.authorityListToSet(auth.getAuthorities());
		if (roles.contains("ROLE_ADMIN")) return "ADMIN";
		if (roles.contains("ROLE_INSTRUCTOR")) return "INSTRUCTOR";
		if (roles.contains("ROLE_ALUMNO")) return "ALUMNO";
		return "";
	}
}
