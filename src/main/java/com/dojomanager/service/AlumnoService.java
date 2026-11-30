package com.dojomanager.service;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.model.*;
import com.dojomanager.repository.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlumnoService {
	private final UsuarioRepository usuarios;
	private final AsistenciaRepository asistencias;
	private final ExamenGradoRepository examenes;
	private final PagoRepository pagos;
	private final PasswordEncoder encoder;

	public AlumnoService(UsuarioRepository usuarios, AsistenciaRepository asistencias,
			ExamenGradoRepository examenes, PagoRepository pagos, PasswordEncoder encoder) {
		this.encoder = encoder;
		this.usuarios = usuarios;
		this.asistencias = asistencias;
		this.examenes = examenes;
		this.pagos = pagos;
	}

	private Alumno alumnoActual(String username) {
		Usuario u = usuarios.findByUsername(username).orElseThrow();
		if (u.getAlumno() == null) throw new IllegalArgumentException("El usuario no es un alumno");
		return u.getAlumno();
	}

	@Transactional(readOnly = true)
	public PerfilDto perfil(String username) {
		Alumno a = alumnoActual(username);
		return new PerfilDto(a.getNombre(), a.getCinturonActual());
	}

	@Transactional(readOnly = true)
	public AsistenciaResumen asistencia(String username) {
		Alumno a = alumnoActual(username);
		List<Asistencia> todas = asistencias.findByAlumnoIdOrderByClaseFechaDesc(a.getId());
		YearMonth mes = YearMonth.now();
		List<Asistencia> delMes = todas.stream()
				.filter(x -> YearMonth.from(x.getClase().getFecha()).equals(mes)).toList();
		int presentes = (int) delMes.stream().filter(x -> x.getEstado() == EstadoAsistencia.PRESENTE).count();
		int total = delMes.size();
		double pct = total == 0 ? 0 : Math.round(presentes * 1000.0 / total) / 10.0;
		List<HistorialAsistenciaDto> historial = todas.stream()
				.map(x -> new HistorialAsistenciaDto(x.getClase().getFecha(), x.getClase().getTemaEntrenamiento(),
						x.getEstado().name()))
				.toList();
		return new AsistenciaResumen(pct, presentes, total, historial);
	}

	@Transactional(readOnly = true)
	public List<ExamenDto> examenes(String username) {
		Alumno a = alumnoActual(username);
		return examenes.findByAlumnoIdOrderByFechaExamenDesc(a.getId()).stream()
				.map(e -> new ExamenDto(e.getId(), a.getId(), a.getNombre(), e.getCinturonAspirado(),
						e.getFechaExamen(), e.getResultado().name(), e.getCalificacionTecnica()))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<PagoDto> pagos(String username) {
		Alumno a = alumnoActual(username);
		LocalDate hoy = LocalDate.now();
		return pagos.findByAlumnoIdOrderByAnioDescMesDesc(a.getId()).stream().map(p -> {
			return new PagoDto(p.getId(), p.getMes(), p.getAnio(), p.getMonto(), p.getFechaVencimiento(), p.estadoVisible(hoy));
		}).toList();
	}

	// ---------- Mi perfil (datos personales) ----------
	private MiPerfilDto aPerfil(Usuario u) {
		Alumno a = u.getAlumno();
		return new MiPerfilDto(u.getUsername(), a.getNombre(), a.getFechaNacimiento(), a.getTelefono(),
				a.getDireccion(), a.getContactoEmergencia(), a.getCinturonActual(),
				a.getGrupo() == null ? null : a.getGrupo().getNombre());
	}

	@Transactional(readOnly = true)
	public MiPerfilDto miPerfil(String username) {
		Usuario u = usuarios.findByUsername(username).orElseThrow();
		alumnoActual(username);
		return aPerfil(u);
	}

	/**
	 * Actualiza SOLO nombre, fecha de nacimiento, teléfono, dirección y contacto de emergencia
	 * del alumno autenticado (y opcionalmente su contraseña). El alumno se obtiene del token,
	 * nunca de un id enviado por el cliente, y el DTO no contiene cinturón ni grupo.
	 */
	@Transactional
	public MiPerfilDto actualizarMiPerfil(String username, MiPerfilRequest r) {
		Usuario u = usuarios.findByUsername(username).orElseThrow();
		Alumno a = alumnoActual(username);

		String nombre = Texto.requerido(r.nombre(), "El nombre", 100);
		if (r.fechaNacimiento() != null && !r.fechaNacimiento().isBefore(LocalDate.now()))
			throw new IllegalArgumentException("La fecha de nacimiento debe ser anterior a hoy");
		String telefono = Texto.opcional(r.telefono(), "El teléfono", 30);
		if (telefono != null && !telefono.matches("[0-9+()\\-\\s.]+"))
			throw new IllegalArgumentException("El teléfono solo puede contener números, espacios y + ( ) - .");
		String direccion = Texto.opcional(r.direccion(), "La dirección", 150);
		String emergencia = Texto.opcional(r.contactoEmergencia(), "El contacto de emergencia", 120);

		// Cambio de contraseña (opcional): exige la contraseña actual
		if (Texto.hay(r.passwordNueva())) {
			if (!Texto.hay(r.passwordActual()) || !encoder.matches(r.passwordActual(), u.getPassword()))
				throw new IllegalArgumentException("La contraseña actual no es correcta");
			Texto.validarPassword(r.passwordNueva());
			u.setPassword(encoder.encode(r.passwordNueva()));
		}

		a.setNombre(nombre);
		a.setFechaNacimiento(r.fechaNacimiento());
		a.setTelefono(telefono);
		a.setDireccion(direccion);
		a.setContactoEmergencia(emergencia);
		return aPerfil(u);
	}
}
