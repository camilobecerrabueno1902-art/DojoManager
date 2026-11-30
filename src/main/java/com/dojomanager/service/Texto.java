package com.dojomanager.service;

/** Utilidades de validación de texto compartidas por los servicios. */
public final class Texto {
	private Texto() {}

	/** Devuelve el texto sin espacios laterales, o null si es nulo o vacío. */
	public static String limpio(String v) {
		if (v == null) return null;
		String t = v.trim();
		return t.isEmpty() ? null : t;
	}

	public static String requerido(String v, String campo, int max) {
		String t = limpio(v);
		if (t == null) throw new IllegalArgumentException(campo + " es obligatorio");
		if (t.length() > max) throw new IllegalArgumentException(campo + " no puede superar " + max + " caracteres");
		return t;
	}

	public static String opcional(String v, String campo, int max) {
		String t = limpio(v);
		if (t != null && t.length() > max) throw new IllegalArgumentException(campo + " no puede superar " + max + " caracteres");
		return t;
	}

	public static boolean hay(String v) {
		return v != null && !v.isBlank();
	}

	public static void validarPassword(String p) {
		if (p.length() < 6 || p.length() > 72)
			throw new IllegalArgumentException("La contraseña debe tener entre 6 y 72 caracteres");
	}
}
