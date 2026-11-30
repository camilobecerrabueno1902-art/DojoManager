package com.dojomanager.service;

import com.dojomanager.dto.Dtos.*;
import com.dojomanager.model.*;
import com.dojomanager.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Operaciones CRUD del panel de administración (instructores, alumnos y grupos + sus cuentas). */
@Service
public class AdminService {
	private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._-]{3,50}$");

	private final UsuarioRepository usuarios;
	private final InstructorRepository instructores;
	private final AlumnoRepository alumnos;
	private final GrupoRepository grupos;
	private final ClaseRepository clases;
	private final AsistenciaRepository asistencias;
	private final ExamenGradoRepository examenes;
	private final PagoRepository pagos;
	private final PasswordEncoder encoder;
	private final AsignacionGrupoService asignacion;

	public AdminService(UsuarioRepository usuarios, InstructorRepository instructores, AlumnoRepository alumnos,
			GrupoRepository grupos, ClaseRepository clases, AsistenciaRepository asistencias,
			ExamenGradoRepository examenes, PagoRepository pagos, PasswordEncoder encoder,
			AsignacionGrupoService asignacion) {
		this.usuarios = usuarios;
		this.instructores = instructores;
		this.alumnos = alumnos;
		this.grupos = grupos;
		this.clases = clases;
		this.asistencias = asistencias;
		this.examenes = examenes;
		this.pagos = pagos;
		this.encoder = encoder;
		this.asignacion = asignacion;
	}

	// =====================================================================
	//  Cuentas de usuario (usuarios)
	// =====================================================================
	private void validarUsername(String u) {
		if (!USERNAME.matcher(u).matches())
			throw new IllegalArgumentException("El usuario debe tener 3-50 caracteres (letras, números, punto, guion o guion bajo)");
		if (usuarios.existsByUsername(u))
			throw new IllegalArgumentException("El usuario '" + u + "' ya existe");
	}

	private void crearCuenta(Rol rol, Alumno alumno, Instructor instructor, String username, String password) {
		String user = Texto.limpio(username);
		if (user == null || !Texto.hay(password))
			throw new IllegalArgumentException("Usuario y contraseña son obligatorios para crear la cuenta");
		validarUsername(user);
		Texto.validarPassword(password);
		Usuario u = new Usuario();
		u.setUsername(user);
		u.setPassword(encoder.encode(password));
		u.setRol(rol);
		u.setAlumno(alumno);
		u.setInstructor(instructor);
		usuarios.save(u);
	}

	/** Actualiza la cuenta existente (usuario y/o contraseña) o la crea si aún no tenía. */
	private void actualizarCuenta(Optional<Usuario> actual, Rol rol, Alumno alumno, Instructor instructor,
			String username, String password) {
		String user = Texto.limpio(username);
		if (actual.isEmpty()) {
			if (user == null && !Texto.hay(password)) return;       // sin cuenta y no se pidió crearla
			crearCuenta(rol, alumno, instructor, user, password);
			return;
		}
		Usuario u = actual.get();
		if (user != null && !user.equals(u.getUsername())) {
			validarUsername(user);
			u.setUsername(user);
		}
		if (Texto.hay(password)) {
			Texto.validarPassword(password);
			u.setPassword(encoder.encode(password));
		}
		usuarios.save(u);
	}

	// =====================================================================
	//  Instructores
	// =====================================================================
	private InstructorAdminDto aDto(Instructor i) {
		String username = usuarios.findByInstructorId(i.getId()).map(Usuario::getUsername).orElse(null);
		return new InstructorAdminDto(i.getId(), i.getNombre(), i.getEspecialidad(), i.getContacto(), username,
				grupos.countByInstructorId(i.getId()));
	}

	private void aplicar(Instructor i, InstructorAdminRequest r) {
		i.setNombre(Texto.requerido(r.nombre(), "El nombre", 100));
		i.setEspecialidad(Texto.opcional(r.especialidad(), "La especialidad", 100));
		i.setContacto(Texto.opcional(r.contacto(), "El contacto", 100));
	}

	@Transactional(readOnly = true)
	public List<InstructorAdminDto> listarInstructores() {
		return instructores.findAll().stream()
				.sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
				.map(this::aDto).toList();
	}

	@Transactional
	public InstructorAdminDto crearInstructor(InstructorAdminRequest r) {
		Instructor i = new Instructor();
		aplicar(i, r);
		i = instructores.save(i);
		crearCuenta(Rol.INSTRUCTOR, null, i, r.username(), r.password());
		return aDto(i);
	}

	@Transactional
	public InstructorAdminDto actualizarInstructor(Long id, InstructorAdminRequest r) {
		Instructor i = instructores.findById(id).orElseThrow();
		aplicar(i, r);
		actualizarCuenta(usuarios.findByInstructorId(id), Rol.INSTRUCTOR, null, i, r.username(), r.password());
		return aDto(instructores.save(i));
	}

	@Transactional
	public void eliminarInstructor(Long id) {
		Instructor i = instructores.findById(id).orElseThrow();
		if (grupos.countByInstructorId(id) > 0)
			throw new IllegalArgumentException("El instructor tiene grupos a cargo. Reasígnelos a otro instructor antes de eliminarlo");
		if (clases.countByInstructorId(id) > 0)
			throw new IllegalArgumentException("El instructor tiene clases registradas y no se puede eliminar (conserva el historial de asistencia)");
		usuarios.findByInstructorId(id).ifPresent(usuarios::delete);
		instructores.delete(i);
	}

	// =====================================================================
	//  Grupos
	// =====================================================================
	private GrupoDto aDto(Grupo g) {
		return new GrupoDto(g.getId(), g.getNombre(), g.getHorario(), g.getDescripcion(),
				g.getInstructor().getId(), g.getInstructor().getNombre(), alumnos.countByGrupoId(g.getId()));
	}

	private Grupo buscarGrupoOpcional(Long grupoId) {
		if (grupoId == null) return null;
		return grupos.findById(grupoId).orElseThrow(() -> new IllegalArgumentException("El grupo seleccionado no existe"));
	}

	private void aplicar(Grupo g, GrupoAdminRequest r) {
		g.setNombre(Texto.requerido(r.nombre(), "El nombre del grupo", 100));
		g.setHorario(Texto.opcional(r.horario(), "El horario", 100));
		g.setDescripcion(Texto.opcional(r.descripcion(), "La descripción", 255));
		if (r.instructorId() == null) throw new IllegalArgumentException("Seleccione el instructor responsable");
		g.setInstructor(instructores.findById(r.instructorId())
				.orElseThrow(() -> new IllegalArgumentException("El instructor seleccionado no existe")));
	}

	@Transactional(readOnly = true)
	public List<GrupoDto> listarGrupos() {
		return grupos.findAllByOrderByNombre().stream().map(this::aDto).toList();
	}

	@Transactional
	public GrupoDto crearGrupo(GrupoAdminRequest r) {
		Grupo g = new Grupo();
		aplicar(g, r);
		return aDto(grupos.save(g));
	}

	@Transactional
	public GrupoDto actualizarGrupo(Long id, GrupoAdminRequest r) {
		Grupo g = grupos.findById(id).orElseThrow();
		Long instructorAnterior = g.getInstructor().getId();
		aplicar(g, r);
		// Si cambia el instructor responsable, sus clases futuras pasan al nuevo instructor.
		// Las clases pasadas conservan al instructor que las dictó (historial).
		if (!instructorAnterior.equals(g.getInstructor().getId())) {
			clases.findByGrupoIdAndFechaGreaterThanEqual(id, LocalDate.now())
					.forEach(c -> c.setInstructor(g.getInstructor()));
		}
		return aDto(grupos.save(g));
	}

	@Transactional
	public void eliminarGrupo(Long id) {
		Grupo g = grupos.findById(id).orElseThrow();
		if (alumnos.countByGrupoId(id) > 0)
			throw new IllegalArgumentException("El grupo tiene alumnos. Muévalos a otro grupo antes de eliminarlo");
		clases.findByGrupoId(id).forEach(c -> c.setGrupo(null));    // las clases quedan como generales
		grupos.delete(g);
	}

	/** Mueve varios alumnos al grupo destino (actualiza también sus inscripciones a clases futuras). */
	@Transactional
	public List<AlumnoAdminDto> moverAlumnos(Long grupoDestinoId, MoverAlumnosRequest r) {
		Grupo destino = grupos.findById(grupoDestinoId).orElseThrow();
		if (r == null || r.alumnoIds() == null || r.alumnoIds().isEmpty())
			throw new IllegalArgumentException("Seleccione al menos un alumno");
		List<Alumno> movidos = new ArrayList<>();
		for (Long id : r.alumnoIds()) {
			Alumno a = alumnos.findById(id).orElseThrow();
			Grupo anterior = a.getGrupo();
			a.setGrupo(destino);
			asignacion.sincronizarInscripciones(a, anterior, destino);
			movidos.add(a);
		}
		return movidos.stream().map(this::aDto).toList();
	}

	// =====================================================================
	//  Alumnos
	// =====================================================================
	private AlumnoAdminDto aDto(Alumno a) {
		Grupo g = a.getGrupo();
		String username = usuarios.findByAlumnoId(a.getId()).map(Usuario::getUsername).orElse(null);
		return new AlumnoAdminDto(a.getId(), a.getNombre(), a.getFechaNacimiento(), a.getCinturonActual(),
				a.getTelefono(), a.getDireccion(), a.getContactoEmergencia(),
				g == null ? null : g.getId(), g == null ? null : g.getNombre(),
				g == null ? null : g.getInstructor().getNombre(), username);
	}

	private void aplicar(Alumno a, AlumnoAdminRequest r) {
		a.setNombre(Texto.requerido(r.nombre(), "El nombre", 100));
		if (r.fechaNacimiento() != null && !r.fechaNacimiento().isBefore(LocalDate.now()))
			throw new IllegalArgumentException("La fecha de nacimiento debe ser anterior a hoy");
		a.setFechaNacimiento(r.fechaNacimiento());
		String cinturon = Texto.opcional(r.cinturonActual(), "El cinturón", 30);
		if (cinturon != null) a.setCinturonActual(cinturon);            // vacío = se conserva el actual
		a.setTelefono(Texto.opcional(r.telefono(), "El teléfono", 30));
		a.setDireccion(Texto.opcional(r.direccion(), "La dirección", 150));
		a.setContactoEmergencia(Texto.opcional(r.contactoEmergencia(), "El contacto de emergencia", 120));
	}

	@Transactional(readOnly = true)
	public List<AlumnoAdminDto> listarAlumnos(Long grupoId) {
		List<Alumno> lista = grupoId == null ? alumnos.findAllByOrderByNombre()
				: alumnos.findByGrupoIdOrderByNombre(grupoId);
		return lista.stream().map(this::aDto).toList();
	}

	@Transactional(readOnly = true)
	public List<AlumnoAdminDto> alumnosDeGrupo(Long grupoId) {
		grupos.findById(grupoId).orElseThrow();
		return listarAlumnos(grupoId);
	}

	@Transactional
	public AlumnoAdminDto crearAlumno(AlumnoAdminRequest r) {
		Alumno a = new Alumno();
		aplicar(a, r);
		Grupo g = buscarGrupoOpcional(r.grupoId());
		a.setGrupo(g);
		a = alumnos.save(a);
		crearCuenta(Rol.ALUMNO, a, null, r.username(), r.password());
		asignacion.sincronizarInscripciones(a, null, g);
		return aDto(a);
	}

	@Transactional
	public AlumnoAdminDto actualizarAlumno(Long id, AlumnoAdminRequest r) {
		Alumno a = alumnos.findById(id).orElseThrow();
		Grupo anterior = a.getGrupo();
		Grupo nuevo = buscarGrupoOpcional(r.grupoId());
		aplicar(a, r);
		a.setGrupo(nuevo);
		actualizarCuenta(usuarios.findByAlumnoId(id), Rol.ALUMNO, a, null, r.username(), r.password());
		asignacion.sincronizarInscripciones(a, anterior, nuevo);
		return aDto(alumnos.save(a));
	}

	/** Elimina al alumno, su cuenta y todo su historial (inscripciones, asistencias, exámenes y pagos). */
	@Transactional
	public void eliminarAlumno(Long id) {
		Alumno a = alumnos.findById(id).orElseThrow();
		clases.eliminarInscripcionesDeAlumno(id);
		asistencias.deleteByAlumnoId(id);
		examenes.deleteByAlumnoId(id);
		pagos.deleteByAlumnoId(id);
		usuarios.findByAlumnoId(id).ifPresent(usuarios::delete);
		alumnos.delete(a);
	}

	// =====================================================================
	//  Pagos / mensualidades (exclusivo de ADMIN)
	// =====================================================================
	private PagoAlumnoDto aDto(Pago p) {
		Alumno a = p.getAlumno();
		Grupo g = a.getGrupo();
		return new PagoAlumnoDto(p.getId(), a.getId(), a.getNombre(), g == null ? null : g.getId(),
				g == null ? null : g.getNombre(), p.getMes(), p.getAnio(), p.getMonto(), p.getFechaVencimiento(),
				p.estadoVisible(LocalDate.now()));
	}

	/** Solo se guarda AL_DIA o PENDIENTE; VENCIDA se deduce de la fecha de vencimiento. */
	private String estadoPago(String estado) {
		String e = Texto.opcional(estado, "El estado", 15);
		if (e == null) return "PENDIENTE";
		e = e.toUpperCase();
		if (!e.equals("AL_DIA") && !e.equals("PENDIENTE"))
			throw new IllegalArgumentException("El estado debe ser AL_DIA o PENDIENTE (VENCIDA se calcula según la fecha de vencimiento)");
		return e;
	}

	private void aplicar(Pago p, PagoAdminRequest r) {
		if (r == null || r.alumnoId() == null) throw new IllegalArgumentException("Seleccione el alumno");
		Alumno a = alumnos.findById(r.alumnoId())
				.orElseThrow(() -> new IllegalArgumentException("El alumno seleccionado no existe"));
		if (r.mes() == null || r.mes() < 1 || r.mes() > 12)
			throw new IllegalArgumentException("El mes debe estar entre 1 y 12");
		if (r.anio() == null || r.anio() < 2000 || r.anio() > 2100)
			throw new IllegalArgumentException("El año debe estar entre 2000 y 2100");
		BigDecimal monto = r.monto();
		if (monto == null || monto.signum() <= 0) throw new IllegalArgumentException("El monto debe ser mayor que cero");
		if (monto.stripTrailingZeros().scale() > 2) throw new IllegalArgumentException("El monto admite máximo 2 decimales");
		if (monto.compareTo(new BigDecimal("99999999.99")) > 0) throw new IllegalArgumentException("El monto es demasiado alto");
		if (r.fechaVencimiento() == null) throw new IllegalArgumentException("La fecha de vencimiento es obligatoria");
		boolean duplicado = p.getId() == null
				? pagos.existsByAlumnoIdAndMesAndAnio(a.getId(), r.mes(), r.anio())
				: pagos.existsByAlumnoIdAndMesAndAnioAndIdNot(a.getId(), r.mes(), r.anio(), p.getId());
		if (duplicado) throw new IllegalArgumentException("Ya existe una mensualidad de " + a.getNombre() + " para " + r.mes() + "/" + r.anio());
		p.setAlumno(a);
		p.setMes(r.mes());
		p.setAnio(r.anio());
		p.setMonto(monto);
		p.setFechaVencimiento(r.fechaVencimiento());
		p.setEstado(estadoPago(r.estado()));
	}

	@Transactional(readOnly = true)
	public List<PagoAlumnoDto> listarPagos(Long alumnoId) {
		List<Pago> lista = alumnoId == null ? pagos.findAllByOrderByAnioDescMesDesc()
				: pagos.findByAlumnoIdOrderByAnioDescMesDesc(alumnoId);
		return lista.stream().map(this::aDto).toList();
	}

	@Transactional
	public PagoAlumnoDto crearPago(PagoAdminRequest r) {
		Pago p = new Pago();
		aplicar(p, r);
		return aDto(pagos.save(p));
	}

	@Transactional
	public PagoAlumnoDto actualizarPago(Long id, PagoAdminRequest r) {
		Pago p = pagos.findById(id).orElseThrow();
		aplicar(p, r);
		return aDto(pagos.save(p));
	}

	/** Cambia solo el estado (p. ej. marcar como pagado). */
	@Transactional
	public PagoAlumnoDto cambiarEstadoPago(Long id, PagoEstadoRequest r) {
		Pago p = pagos.findById(id).orElseThrow();
		p.setEstado(estadoPago(r == null ? null : r.estado()));
		return aDto(pagos.save(p));
	}

	@Transactional
	public void eliminarPago(Long id) {
		pagos.delete(pagos.findById(id).orElseThrow());
	}
}
