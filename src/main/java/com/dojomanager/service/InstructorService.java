package com.dojomanager.service;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.model.*;
import com.dojomanager.repository.*;
import java.time.LocalDate;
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
	private final GrupoRepository grupos;
	private final PagoRepository pagos;
	private final AsignacionGrupoService asignacion;

	public InstructorService(UsuarioRepository usuarios, AlumnoRepository alumnos, ClaseRepository clases,
			AsistenciaRepository asistencias, ExamenGradoRepository examenes, GrupoRepository grupos,
			PagoRepository pagos, AsignacionGrupoService asignacion) {
		this.usuarios = usuarios;
		this.alumnos = alumnos;
		this.clases = clases;
		this.asistencias = asistencias;
		this.examenes = examenes;
		this.grupos = grupos;
		this.pagos = pagos;
		this.asignacion = asignacion;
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

	/** Valida en backend que el grupo exista y pertenezca al instructor autenticado. */
	private Grupo grupoDelInstructor(Instructor i, Long grupoId) {
		Grupo g = grupos.findById(grupoId).orElseThrow();
		if (!g.getInstructor().getId().equals(i.getId()))
			throw new IllegalArgumentException("El grupo no pertenece a este instructor");
		return g;
	}

	private AlumnoDto aDto(Alumno a) {
		Grupo g = a.getGrupo();
		return new AlumnoDto(a.getId(), a.getNombre(), a.getFechaNacimiento(), a.getCinturonActual(),
				g == null ? null : g.getId(), g == null ? null : g.getNombre());
	}

	private ClaseDto aDto(Clase c) {
		Grupo g = c.getGrupo();
		return new ClaseDto(c.getId(), c.getFecha(), c.getHora(), c.getTemaEntrenamiento(),
				g == null ? null : g.getId(), g == null ? null : g.getNombre());
	}

	private GrupoDto aDto(Grupo g) {
		return new GrupoDto(g.getId(), g.getNombre(), g.getHorario(), g.getDescripcion(),
				g.getInstructor().getId(), g.getInstructor().getNombre(), alumnos.countByGrupoId(g.getId()));
	}

	// ---------- Grupos ----------
	@Transactional(readOnly = true)
	public List<GrupoDto> listarGrupos(String username) {
		Instructor i = instructorActual(username);
		return grupos.findByInstructorIdOrderByNombre(i.getId()).stream().map(this::aDto).toList();
	}

	@Transactional
	public GrupoDto crearGrupo(String username, GrupoRequest r) {
		Instructor i = instructorActual(username);
		Grupo g = new Grupo();
		aplicar(g, r);
		g.setInstructor(i);
		return aDto(grupos.save(g));
	}

	@Transactional
	public GrupoDto actualizarGrupo(String username, Long id, GrupoRequest r) {
		Grupo g = grupoDelInstructor(instructorActual(username), id);
		aplicar(g, r);
		return aDto(grupos.save(g));
	}

	@Transactional
	public void eliminarGrupo(String username, Long id) {
		Grupo g = grupoDelInstructor(instructorActual(username), id);
		if (alumnos.countByGrupoId(id) > 0)
			throw new IllegalArgumentException("El grupo tiene alumnos. Pida al administrador que los mueva a otro grupo antes de eliminarlo");
		clases.findByGrupoId(id).forEach(c -> c.setGrupo(null));   // las clases pasan a ser generales
		grupos.delete(g);
	}

	private void aplicar(Grupo g, GrupoRequest r) {
		g.setNombre(Texto.requerido(r.nombre(), "El nombre del grupo", 100));
		g.setHorario(Texto.opcional(r.horario(), "El horario", 100));
		g.setDescripcion(Texto.opcional(r.descripcion(), "La descripción", 255));
	}

	@Transactional(readOnly = true)
	public List<AlumnoDto> alumnosDeGrupo(String username, Long grupoId) {
		Grupo g = grupoDelInstructor(instructorActual(username), grupoId);
		return alumnos.findByGrupoIdOrderByNombre(g.getId()).stream().map(this::aDto).toList();
	}

	// ---------- Alumnos ----------
	/** grupoId = null -> alumnos de todos los grupos del instructor. */
	@Transactional(readOnly = true)
	public List<AlumnoDto> listarAlumnos(String username, Long grupoId) {
		Instructor i = instructorActual(username);
		List<Alumno> lista = grupoId == null
				? alumnos.findByGrupoInstructorIdOrderByNombre(i.getId())
				: alumnos.findByGrupoIdOrderByNombre(grupoDelInstructor(i, grupoId).getId());
		return lista.stream().map(this::aDto).toList();
	}

	// ---------- Asignar alumnos ya existentes a mis grupos (el instructor NO crea alumnos) ----------
	/** Alumnos sin grupo + alumnos de otros grupos del mismo instructor. Nunca los de otro instructor. */
	@Transactional(readOnly = true)
	public List<AlumnoDisponibleDto> alumnosDisponibles(String username) {
		Instructor i = instructorActual(username);
		return alumnos.findDisponiblesParaInstructor(i.getId()).stream()
				.map(a -> new AlumnoDisponibleDto(a.getId(), a.getNombre(), a.getCinturonActual(),
						a.getGrupo() == null ? null : a.getGrupo().getId(),
						a.getGrupo() == null ? null : a.getGrupo().getNombre()))
				.toList();
	}

	/**
	 * Asigna alumnos existentes a un grupo del instructor. Se valida todo antes de modificar nada:
	 * el grupo debe ser suyo y cada alumno debe estar sin grupo o en otro grupo del mismo instructor.
	 * Reutiliza la lógica de AdminService (sale de clases futuras del grupo anterior, entra a las del nuevo).
	 */
	@Transactional
	public List<AlumnoDto> asignarAlumnos(String username, Long grupoId, AsignarAlumnosRequest r) {
		Instructor i = instructorActual(username);
		Grupo destino = grupoDelInstructor(i, grupoId);
		Set<Long> ids = new LinkedHashSet<>();
		if (r != null) {
			if (r.alumnoId() != null) ids.add(r.alumnoId());
			if (r.alumnoIds() != null) {
				for (Long id : r.alumnoIds()) {
					if (id == null) throw new IllegalArgumentException("Identificador de alumno inválido");
					ids.add(id);
				}
			}
		}
		if (ids.isEmpty()) throw new IllegalArgumentException("Seleccione al menos un alumno");
		List<Alumno> aAsignar = new ArrayList<>();
		for (Long id : ids) {
			Alumno a = alumnos.findById(id)
					.orElseThrow(() -> new IllegalArgumentException("El alumno seleccionado no existe"));
			Grupo actual = a.getGrupo();
			if (actual != null && !actual.getInstructor().getId().equals(i.getId()))
				throw new IllegalArgumentException("El alumno " + a.getNombre() + " pertenece al grupo de otro instructor");
			aAsignar.add(a);
		}
		List<AlumnoDto> resultado = new ArrayList<>();
		for (Alumno a : aAsignar) {       // si ya estaba en este grupo no cambia nada
			asignacion.asignar(a, destino);
			resultado.add(aDto(a));
		}
		return resultado;
	}

	// ---------- Pagos de mis alumnos (SOLO LECTURA) ----------
	private PagoDto aDto(Pago p, LocalDate hoy) {
		return new PagoDto(p.getId(), p.getMes(), p.getAnio(), p.getMonto(), p.getFechaVencimiento(), p.estadoVisible(hoy));
	}

	/** Historial de pagos de un alumno; el alumno debe estar en un grupo del instructor autenticado. */
	@Transactional(readOnly = true)
	public List<PagoDto> pagosDeAlumno(String username, Long alumnoId) {
		Instructor i = instructorActual(username);
		Alumno a = alumnos.findById(alumnoId).orElseThrow();
		if (a.getInstructor() == null || !a.getInstructor().getId().equals(i.getId()))
			throw new IllegalArgumentException("El alumno no pertenece a ningún grupo de este instructor");
		LocalDate hoy = LocalDate.now();
		return pagos.findByAlumnoIdOrderByAnioDescMesDesc(a.getId()).stream().map(p -> aDto(p, hoy)).toList();
	}

	/** Pagos de los alumnos de todos mis grupos (o de uno, con grupoId). Más recientes primero. */
	@Transactional(readOnly = true)
	public List<PagoAlumnoDto> pagosDeMisAlumnos(String username, Long grupoId) {
		Instructor i = instructorActual(username);
		List<Pago> lista = grupoId == null
				? pagos.findByAlumnoGrupoInstructorIdOrderByAnioDescMesDesc(i.getId())
				: pagos.findByAlumnoGrupoIdOrderByAnioDescMesDesc(grupoDelInstructor(i, grupoId).getId());
		LocalDate hoy = LocalDate.now();
		return lista.stream().map(p -> {
			Alumno a = p.getAlumno();
			return new PagoAlumnoDto(p.getId(), a.getId(), a.getNombre(), a.getGrupo().getId(), a.getGrupo().getNombre(),
					p.getMes(), p.getAnio(), p.getMonto(), p.getFechaVencimiento(), p.estadoVisible(hoy));
		}).toList();
	}

	// ---------- Clases ----------
	@Transactional(readOnly = true)
	public List<ClaseDto> listarClases(String username, Long grupoId) {
		Instructor i = instructorActual(username);
		List<Clase> lista = grupoId == null
				? clases.findByInstructorIdOrderByFechaDescHoraDesc(i.getId())
				: clases.findByInstructorIdAndGrupoIdOrderByFechaDescHoraDesc(i.getId(),
						grupoDelInstructor(i, grupoId).getId());
		return lista.stream().map(this::aDto).toList();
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
		List<Alumno> inscritos;
		if (r.grupoId() != null) {                       // clase de un grupo concreto
			Grupo g = grupoDelInstructor(i, r.grupoId());
			c.setGrupo(g);
			inscritos = alumnos.findByGrupoIdOrderByNombre(g.getId());
		} else {                                         // clase general: todos sus grupos
			inscritos = alumnos.findByGrupoInstructorIdOrderByNombre(i.getId());
		}
		c.setAlumnos(new HashSet<>(inscritos));
		return aDto(clases.save(c));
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
		return examenes.findByAlumnoGrupoInstructorIdOrderByFechaExamenDesc(i.getId()).stream().map(this::aDto).toList();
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
			// getInstructor() se deriva del grupo del alumno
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
