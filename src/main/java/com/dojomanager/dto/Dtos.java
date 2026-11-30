package com.dojomanager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Dtos {
	public record LoginRequest(String username, String password) {}
	public record LoginResponse(String token, String rol, String nombre) {}

	// ---------- Clases (grupoId opcional: null = todos los grupos del instructor) ----------
	public record ClaseRequest(LocalDate fecha, LocalTime hora, String tema, Long grupoId) {}
	public record ClaseDto(Long id, LocalDate fecha, LocalTime hora, String tema, Long grupoId, String grupo) {}

	public record AlumnoDto(Long id, String nombre, LocalDate fechaNacimiento, String cinturonActual,
			Long grupoId, String grupo) {}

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
	/** Pago junto con el alumno al que pertenece (vistas de instructor, solo lectura, y de admin). */
	public record PagoAlumnoDto(Long id, Long alumnoId, String alumno, Long grupoId, String grupo, int mes, int anio,
			BigDecimal monto, LocalDate fechaVencimiento, String estado) {}
	public record PerfilDto(String nombre, String cinturonActual) {}

	// ---------- Alumno: mi perfil (solo datos personales; cinturón y grupo son de solo lectura) ----------
	public record MiPerfilDto(String username, String nombre, LocalDate fechaNacimiento, String telefono,
			String direccion, String contactoEmergencia, String cinturonActual, String grupo) {}
	/** Deliberadamente SIN cinturón, grupo, pagos ni exámenes: no se pueden modificar desde aquí. */
	public record MiPerfilRequest(String nombre, LocalDate fechaNacimiento, String telefono, String direccion,
			String contactoEmergencia, String passwordActual, String passwordNueva) {}

	// ---------- Grupos (instructor y admin) ----------
	public record GrupoRequest(String nombre, String horario, String descripcion) {}
	public record GrupoDto(Long id, String nombre, String horario, String descripcion,
			Long instructorId, String instructor, long totalAlumnos) {}

	// ---------- Admin ----------
	public record InstructorAdminRequest(String nombre, String especialidad, String contacto,
			String username, String password) {}
	public record InstructorAdminDto(Long id, String nombre, String especialidad, String contacto,
			String username, long totalGrupos) {}

	public record AlumnoAdminRequest(String nombre, LocalDate fechaNacimiento, String cinturonActual,
			String telefono, String direccion, String contactoEmergencia, Long grupoId,
			String username, String password) {}
	public record AlumnoAdminDto(Long id, String nombre, LocalDate fechaNacimiento, String cinturonActual,
			String telefono, String direccion, String contactoEmergencia, Long grupoId, String grupo,
			String instructor, String username) {}

	public record GrupoAdminRequest(String nombre, String horario, String descripcion, Long instructorId) {}
	public record MoverAlumnosRequest(List<Long> alumnoIds) {}

	// ---------- Instructor: asignar alumnos existentes a sus grupos ----------
	/** Lista básica de alumnos que el instructor puede asignar (sin grupo o de otro grupo suyo). */
	public record AlumnoDisponibleDto(Long id, String nombre, String cinturonActual, Long grupoId, String grupo) {}
	/** Acepta un solo alumno ({"alumnoId":1}) o varios ({"alumnoIds":[1,2]}). */
	public record AsignarAlumnosRequest(Long alumnoId, List<Long> alumnoIds) {}

	// ---------- Admin: gestión de pagos (estado solo AL_DIA o PENDIENTE; VENCIDA se calcula) ----------
	public record PagoAdminRequest(Long alumnoId, Integer mes, Integer anio, BigDecimal monto,
			LocalDate fechaVencimiento, String estado) {}
	public record PagoEstadoRequest(String estado) {}
}
