package com.dojomanager.service;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.model.*;
import com.dojomanager.repository.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InstructorService {
	private final UsuarioRepository usuarios;
	private final AlumnoRepository alumnos;
	private final ClaseRepository clases;
	private final AsistenciaRepository asistencias;
	private final ExamenGradoRepository examenes;

	public InstructorService(UsuarioRepository usuarios, AlumnoRepository alumnos, ClaseRepository clases,
			AsistenciaRepository asistencias, ExamenGradoRepository examenes) {
		this.usuarios = usuarios;
		this.alumnos = alumnos;
		this.clases = clases;
		this.asistencias = asistencias;
		this.examenes = examenes;
	}

	private Instructor instructorActual(String username) {
		Usuario u = usuarios.findByUsername(username).orElseThrow();
		if (u.getInstructor() == null) throw new IllegalArgumentException("El usuario no es un instructor");
		return u.getInstructor();
	}

	private Clase claseDelInstructor(Instructor i, Long claseId) {
		Clase c = clases.findById(claseId).orElseThrow();
		if (!c.getInstructor().getId().equals(i.getId()))
			throw new IllegalArgumentException("La clase no pertenece a este instructor");
		return c;
	}

	// ---------- Alumnos ----------
	@Transactional(readOnly = true)
	public List<AlumnoDto> listarAlumnos(String username) {
		Instructor i = instructorActual(username);
		return alumnos.findByInstructorIdOrderByNombre(i.getId()).stream()
				.map(a -> new AlumnoDto(a.getId(), a.getNombre(), a.getFechaNacimiento(), a.getCinturonActual()))
				.toList();
	}

	// ---------- Clases ----------
	@Transactional(readOnly = true)
	public List<ClaseDto> listarClases(String username) {
		Instructor i = instructorActual(username);
		return clases.findByInstructorIdOrderByFechaDescHoraDesc(i.getId()).stream()
				.map(c -> new ClaseDto(c.getId(), c.getFecha(), c.getHora(), c.getTemaEntrenamiento()))
				.toList();
	}

	@Transactional
	public ClaseDto crearClase(String username, ClaseRequest r) {
		if (r.fecha() == null || r.hora() == null) throw new IllegalArgumentException("Fecha y hora son obligatorias");
		Instructor i = instructorActual(username);
		Clase c = new Clase();
		c.setFecha(r.fecha());
		c.setHora(r.hora());
		c.setTemaEntrenamiento(r.tema());
		c.setInstructor(i);
		c.setAlumnos(new HashSet<>(alumnos.findByInstructorIdOrderByNombre(i.getId())));
		c = clases.save(c);
		return new ClaseDto(c.getId(), c.getFecha(), c.getHora(), c.getTemaEntrenamiento());
	}

	// ---------- Asistencia ----------
	@Transactional(readOnly = true)
	public List<AsistenciaItem> asistenciaDeClase(String username, Long claseId) {
		Clase c = claseDelInstructor(instructorActual(username), claseId);
		Map<Long, Asistencia> registradas = asistencias.findByClaseId(claseId).stream()
				.collect(Collectors.toMap(a -> a.getAlumno().getId(), Function.identity()));
		return c.getAlumnos().stream()
				.sorted(Comparator.comparing(Alumno::getNombre))
				.map(al -> {
					Asistencia a = registradas.get(al.getId());
					return new AsistenciaItem(al.getId(), al.getNombre(),
							a == null ? EstadoAsistencia.AUSENTE.name() : a.getEstado().name());
				}).toList();
	}

	/** Guarda toda la asistencia de la clase en una sola transacción (saveAll). */
	@Transactional
	public void registrarAsistencia(String username, Long claseId, List<AsistenciaRequest> items) {
		Clase c = claseDelInstructor(instructorActual(username), claseId);
		Map<Long, Alumno> inscritos = c.getAlumnos().stream()
				.collect(Collectors.toMap(Alumno::getId, Function.identity()));
		Map<Long, Asistencia> existentes = asistencias.findByClaseId(claseId).stream()
				.collect(Collectors.toMap(a -> a.getAlumno().getId(), Function.identity()));
		List<Asistencia> aGuardar = new ArrayList<>();
		for (AsistenciaRequest it : items) {
			Alumno al = inscritos.get(it.alumnoId());
			if (al == null) throw new IllegalArgumentException("Alumno no inscrito en la clase: " + it.alumnoId());
			Asistencia a = existentes.getOrDefault(al.getId(), new Asistencia());
			a.setAlumno(al);
			a.setClase(c);
			a.setEstado(EstadoAsistencia.valueOf(it.estado()));
			aGuardar.add(a);
		}
		asistencias.saveAll(aGuardar);
	}

	// ---------- Exámenes de grado ----------
	private ExamenDto aDto(ExamenGrado e) {
		return new ExamenDto(e.getId(), e.getAlumno().getId(), e.getAlumno().getNombre(), e.getCinturonAspirado(),
				e.getFechaExamen(), e.getResultado().name(), e.getCalificacionTecnica());
	}

	@Transactional(readOnly = true)
	public List<ExamenDto> listarExamenes(String username) {
		Instructor i = instructorActual(username);
		return examenes.findByAlumnoInstructorIdOrderByFechaExamenDesc(i.getId()).stream().map(this::aDto).toList();
	}

	@Transactional
	public List<ExamenDto> programarExamen(String username, ExamenRequest r) {
		Instructor i = instructorActual(username);
		if (r.alumnoIds() == null || r.alumnoIds().isEmpty())
			throw new IllegalArgumentException("Seleccione al menos un alumno candidato");
		if (r.fechaExamen() == null || r.cinturonAspirado() == null || r.cinturonAspirado().isBlank())
			throw new IllegalArgumentException("Fecha y cinturón aspirado son obligatorios");
		List<ExamenGrado> nuevos = new ArrayList<>();
		for (Long id : r.alumnoIds()) {
			Alumno al = alumnos.findById(id).orElseThrow();
			if (al.getInstructor() == null || !al.getInstructor().getId().equals(i.getId()))
				throw new IllegalArgumentException("El alumno " + al.getNombre() + " no pertenece a este instructor");
			ExamenGrado e = new ExamenGrado();
			e.setAlumno(al);
			e.setCinturonAspirado(r.cinturonAspirado().trim());
			e.setFechaExamen(r.fechaExamen());
			e.setResultado(ResultadoExamen.PENDIENTE);
			nuevos.add(e);
		}
		return examenes.saveAll(nuevos).stream().map(this::aDto).toList();
	}

	@Transactional
	public ExamenDto registrarResultado(String username, Long examenId, ResultadoRequest r) {
		Instructor i = instructorActual(username);
		ExamenGrado e = examenes.findById(examenId).orElseThrow();
		if (e.getAlumno().getInstructor() == null || !e.getAlumno().getInstructor().getId().equals(i.getId()))
			throw new IllegalArgumentException("El examen no pertenece a un alumno de este instructor");
		ResultadoExamen res = ResultadoExamen.valueOf(r.resultado());
		e.setResultado(res);
		e.setCalificacionTecnica(r.calificacionTecnica());
		if (res == ResultadoExamen.APROBADO) {
			e.getAlumno().setCinturonActual(e.getCinturonAspirado());
		}
		return aDto(examenes.save(e));
	}
}
