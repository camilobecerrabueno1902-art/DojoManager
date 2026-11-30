package com.dojomanager.security;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** Construye la cookie HttpOnly JWT_TOKEN (alta y expiración). Único lugar donde se definen sus atributos. */
@Component
public class JwtCookieService {
	public static final String NOMBRE = "JWT_TOKEN";

	private final Duration duracion;
	private final boolean secure;

	public JwtCookieService(@Value("${jwt.expiration-ms}") long expirationMs,
			@Value("${app.cookie.secure:false}") boolean secure) {
		this.duracion = Duration.ofMillis(expirationMs);
		this.secure = secure;
	}

	/** Cookie con el token; dura lo mismo que el JWT. */
	public ResponseCookie crear(String token) {
		return base(token).maxAge(duracion).build();
	}

	/** Cookie vacía con Max-Age=0: el navegador la elimina. */
	public ResponseCookie expirada() {
		return base("").maxAge(Duration.ZERO).build();
	}

	private ResponseCookie.ResponseCookieBuilder base(String valor) {
		return ResponseCookie.from(NOMBRE, valor).httpOnly(true).secure(secure).path("/").sameSite("Lax");
	}
}
