package com.dojomanager.config;

import com.dojomanager.security.JwtAuthFilter;
import com.dojomanager.security.JwtCookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // habilita @PreAuthorize (usado en AdminController)
public class SecurityConfig {
	private final JwtAuthFilter jwtAuthFilter;
	private final JwtCookieService jwtCookies;

	public SecurityConfig(JwtAuthFilter jwtAuthFilter, JwtCookieService jwtCookies) {
		this.jwtAuthFilter = jwtAuthFilter;
		this.jwtCookies = jwtCookies;
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		// CSRF desactivado: el JWT va en una cookie SameSite=Lax (el navegador no la envía en POST/PUT/DELETE
		// entre sitios) y los endpoints de escritura solo aceptan JSON. Revisar si se cambia SameSite a None.
		http.csrf(csrf -> csrf.disable())
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(a -> a
				// recursos estáticos (/css, /js, /images, /webjars...) y los públicos
				.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
				.requestMatchers("/img/**", "/favicon.ico", "/error").permitAll()
				// vistas web públicas y redirecciones de las URLs antiguas *.html
				.requestMatchers("/", "/login", "/logout", "/index.html", "/login.html", "/alumno.html",
						"/instructor.html", "/admin.html").permitAll()
				.requestMatchers("/api/auth/**").permitAll()
				// vistas web por rol
				.requestMatchers("/alumno/**").hasRole("ALUMNO")
				.requestMatchers("/instructor/**").hasRole("INSTRUCTOR")
				.requestMatchers("/admin/**").hasRole("ADMIN")
				// API REST por rol
				.requestMatchers("/api/instructor/**").hasRole("INSTRUCTOR")
				.requestMatchers("/api/alumno/**", "/api/alumnos/mi-perfil").hasRole("ALUMNO")
				.requestMatchers("/api/admin/**").hasRole("ADMIN")
				.anyRequest().authenticated())
			.exceptionHandling(e -> e
				// sin sesión: JSON 401 para /api/**, redirección a /login para las páginas
				.authenticationEntryPoint((req, res, ex) -> {
					if (esApi(req)) json(res, HttpStatus.UNAUTHORIZED, "No autenticado");
					else res.sendRedirect(req.getContextPath() + "/login");
				})
				// rol insuficiente: JSON 403 para /api/**, y para las páginas se vuelve a su panel (vía "/")
				.accessDeniedHandler((req, res, ex) -> {
					if (esApi(req)) json(res, HttpStatus.FORBIDDEN, "Acceso denegado");
					else res.sendRedirect(req.getContextPath() + "/");
				}))
			// POST /logout: expira la cookie JWT_TOKEN y redirige a /login (solo POST, para evitar cierres por enlace)
			.logout(l -> l
				.logoutRequestMatcher(new AntPathRequestMatcher("/logout", "POST"))
				.addLogoutHandler((req, res, auth) ->
						res.addHeader(HttpHeaders.SET_COOKIE, jwtCookies.expirada().toString()))
				.logoutSuccessUrl("/login"))
			.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	private static boolean esApi(HttpServletRequest req) {
		return req.getRequestURI().startsWith(req.getContextPath() + "/api/");
	}

	private static void json(HttpServletResponse res, HttpStatus status, String mensaje) throws IOException {
		res.setStatus(status.value());
		res.setContentType(MediaType.APPLICATION_JSON_VALUE);
		res.setCharacterEncoding(StandardCharsets.UTF_8.name());
		res.getWriter().write("{\"error\":\"" + mensaje + "\"}");
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
}
