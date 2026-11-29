package com.dojomanager.service;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.model.*;
import com.dojomanager.repository.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlumnoService {
	private final UsuarioRepository usuarios;
	private final AsistenciaRepository asistencias;
	private final ExamenGradoRepository examenes;
	private final PagoRepository pagos;

	public AlumnoService(UsuarioRepository usuarios, AsistenciaRepository asistencias,
			ExamenGradoRepository examenes, PagoRepository pagos) {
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
			String estado = p.getEstado();
			if (!"AL_DIA".equals(estado) && p.getFechaVencimiento() != null && p.getFechaVencimiento().isBefore(hoy))
				estado = "VENCIDA";
			return new PagoDto(p.getId(), p.getMes(), p.getAnio(), p.getMonto(), p.getFechaVencimiento(), estado);
		}).toList();
	}
}
