package com.dojomanager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Dtos {
	public record LoginRequest(String username, String password) {}
	public record LoginResponse(String token, String rol, String nombre) {}

	public record ClaseRequest(LocalDate fecha, LocalTime hora, String tema) {}
	public record ClaseDto(Long id, LocalDate fecha, LocalTime hora, String tema) {}

	public record AlumnoDto(Long id, String nombre, LocalDate fechaNacimiento, String cinturonActual) {}

	public record AsistenciaItem(Long alumnoId, String nombre, String estado) {}
	public record AsistenciaRequest(Long alumnoId, String estado) {}

	public record ExamenRequest(List<Long> alumnoIds, String cinturonAspirado, LocalDate fechaExamen) {}
	public record ResultadoRequest(String resultado, Double calificacionTecnica) {}
	public record ExamenDto(Long id, Long alumnoId, String alumno, String cinturonAspirado,
			LocalDate fechaExamen, String resultado, Double calificacionTecnica) {}

	public record HistorialAsistenciaDto(LocalDate fecha, String tema, String estado) {}
	public record AsistenciaResumen(double porcentajeMensual, int presentes, int total,
			List<HistorialAsistenciaDto> historial) {}

	public record PagoDto(Long id, int mes, int anio, BigDecimal monto, LocalDate fechaVencimiento, String estado) {}
	public record PerfilDto(String nombre, String cinturonActual) {}
}
