package com.dojomanager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Autentica la petición con el JWT. Lo busca primero en la cabecera "Authorization: Bearer <token>"
 * (compatibilidad con clientes de API) y después en la cookie HttpOnly JWT_TOKEN (navegador / vistas Thymeleaf).
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
	private final JwtService jwtService;
	private final CustomUserDetailsService userDetailsService;

	public JwtAuthFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
		this.jwtService = jwtService;
		this.userDetailsService = userDetailsService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain chain) throws ServletException, IOException {
		if (SecurityContextHolder.getContext().getAuthentication() == null) {
			for (String token : tokensDe(request)) {
				if (!jwtService.esValido(token)) continue;
				try {
					UserDetails ud = userDetailsService.loadUserByUsername(jwtService.extraerUsername(token));
					UsernamePasswordAuthenticationToken auth =
							new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
					auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(auth);
					break;
				} catch (UsernameNotFoundException e) {
					// token de un usuario que ya no existe: se ignora y se prueba el siguiente
				}
			}
		}
		chain.doFilter(request, response);
	}

	/** Tokens candidatos de la petición, por orden de prioridad: cabecera Bearer y cookie JWT_TOKEN. */
	private List<String> tokensDe(HttpServletRequest request) {
		List<String> tokens = new ArrayList<>(2);
		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith("Bearer ")) {
			tokens.add(header.substring(7));
		}
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie c : cookies) {
				if (JwtCookieService.NOMBRE.equals(c.getName()) && c.getValue() != null && !c.getValue().isBlank()) {
					tokens.add(c.getValue());
				}
			}
		}
		return tokens;
	}
}
