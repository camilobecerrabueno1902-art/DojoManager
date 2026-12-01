# DojoManager
Sistema de control de alumnos, asistencias y grados para academia de artes marciales.

**Integrantes:** J. Thomas Becerra Lozano · Sara Nikolle Bueno Vera · Juan Camilo Becerra Bueno

## Tecnologías
Java 17 · Spring Boot 3.3 · Spring Security + JWT · Spring Data JPA · MySQL · Thymeleaf · HTML/CSS/JS responsive

## Arquitectura (multicapa)
`controller` → `service` → `repository` → `model` (+ `dto`, `security`, `config`)

## Requisitos del proyecto

**Requisitos Funcionales (RF)**
*RF01* – Autenticación y control de acceso por rol: El sistema debe permitir el inicio y cierre de sesión de usuarios autenticados mediante credenciales únicas (username y contraseña), redirigiendo y restringiendo el acceso a las vistas y operaciones según su rol asignado (ADMIN, INSTRUCTOR o ALUMNO).

*RF02* – Gestión integral administrativa (Rol Administrador): El administrador debe poder realizar operaciones CRUD sobre instructores, alumnos, grupos y mensualidades, así como trasladar alumnos entre grupos sincronizando automáticamente sus inscripciones en clases futuras sin alterar el historial pasado.

*RF03* – Gestión de grupos y asignación de alumnos (Rol Instructor): El instructor debe poder crear y administrar sus propios grupos de entrenamiento, programar clases asociadas a un grupo y asignar a sus grupos alumnos existentes que no tengan grupo o que pertenezcan a otro grupo del mismo instructor.

*RF04* – Control académico y consulta de pagos en solo lectura (Rol Instructor): El instructor debe poder registrar la asistencia de los alumnos a sus clases, gestionar y calificar exámenes de grado, y consultar en modo de solo lectura el historial y estado actual de pagos (AL_DIA, PENDIENTE o VENCIDA) de los alumnos pertenecientes a sus grupos.

*RF05* – Consulta de información y autogestión de perfil (Rol Alumno): El alumno debe poder visualizar sus clases programadas, historial de asistencias, resultados de exámenes de grado y estado de mensualidades, además de actualizar sus propios datos de contacto (teléfono, dirección, contacto de emergencia) y contraseña sin posibilidad de modificar campos administrativos como cinturón o grupo.

Requisitos No Funcionales (RNF)
*RNF01* – Seguridad y protección de sesiones: Las contraseñas deben almacenarse cifradas mediante el algoritmo BCrypt y las sesiones deben gestionarse con tokens JWT transmitidos en cookies HttpOnly con bandera SameSite=Lax, validando en el servidor la propiedad de los recursos en cada petición protegida por Spring Security.

*RNF02* – Integridad y consistencia de datos: La base de datos relacional en MySQL debe garantizar la integridad referencial mediante claves foráneas, restricciones de unicidad (como evitar mensualidades duplicadas para un mismo alumno en el mismo mes y año) y bloqueos de eliminación sobre instructores o grupos con dependencias activas.

*RNF03* – Usabilidad y diseño responsivo: La interfaz web construida con plantillas Thymeleaf, HTML5, CSS3 y JavaScript debe adaptarse correctamente a pantallas de escritorio, tabletas y dispositivos móviles, ofreciendo retroalimentación visual clara ante validaciones y estados de pago.

*RNF04* – Mantenibilidad y arquitectura modular: El sistema debe seguir una arquitectura en capas separadas (Entidades JPA, Repositorios, Servicios de negocio, Controladores REST/Web y Fragmentos de vista reutilizables) sobre Java 17 y Spring Boot 3.3 para facilitar futuras ampliaciones sin duplicar lógica.

*RNF05* – Rendimiento y tiempos de respuesta: Las consultas de listados por grupo, filtros de clases y validación de estados de pago deben resolverse en tiempos inferiores a 2 segundos en entorno local, evitando consultas redundantes mediante cargas agrupadas por grupoId.

## Ejecutar
1. **BD nueva:** importar `database/dojomanager.sql` en phpMyAdmin (XAMPP con MySQL encendido).
   **BD existente (v1) con datos:** hacer respaldo y ejecutar UNA vez `database/migracion_v2_grupos_admin.sql` antes de arrancar la v2.
2. Revisar usuario/contraseña de MySQL en `src/main/resources/application.properties`.
3. Run As → Spring Boot App y abrir http://localhost:8080

## Usuarios de prueba
| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | admin | admin123 (cambiar en `app.admin.password`) |
| Instructor | instructor | instructor123 |
| Alumno | alumno1 / alumno2 / alumno3 | alumno123 |

## Endpoints principales
- `POST /api/auth/login` (deja el JWT en la cookie HttpOnly `JWT_TOKEN` y devuelve `{token, rol, nombre}`) · `POST /api/auth/logout` (expira la cookie)
- Instructor: `GET/POST /api/instructor/clases`, `GET/POST /api/instructor/clases/{id}/asistencia`, `GET/POST /api/instructor/examenes`, `PUT /api/instructor/examenes/{id}/resultado`, `GET /api/instructor/alumnos`
- Alumno: `GET /api/alumno/perfil`, `/asistencia`, `/examenes`, `/pagos`

- Alumno (perfil): `GET/PUT /api/alumnos/mi-perfil` (datos personales y cambio opcional de contraseña)
- Instructor (grupos): `GET/POST /api/instructor/grupos`, `PUT/DELETE /api/instructor/grupos/{id}`, `GET /api/instructor/grupos/{id}/alumnos`; `GET /api/instructor/alumnos|clases?grupoId=`; `POST /api/instructor/clases` acepta `grupoId` opcional
- Admin (`ROLE_ADMIN`): `/api/admin/instructores`, `/api/admin/alumnos`, `/api/admin/grupos` (CRUD), `GET /api/admin/grupos/{id}/alumnos`, `POST /api/admin/grupos/{id}/mover-alumnos`
- Instructor (asignar alumnos existentes): `GET /api/instructor/alumnos-disponibles`, `POST /api/instructor/grupos/{id}/alumnos` (`{"alumnoId":1}` o `{"alumnoIds":[1,2]}`). Solo alumnos sin grupo o de otro grupo del mismo instructor; si no, `400`.
- Instructor (pagos, **solo lectura**): `GET /api/instructor/alumnos/{alumnoId}/pagos`, `GET /api/instructor/pagos?grupoId=`
- Admin (pagos, único rol que puede escribir): `GET/POST /api/admin/pagos`, `PUT/DELETE /api/admin/pagos/{id}`, `PATCH /api/admin/pagos/{id}/estado`

Vistas Thymeleaf (`src/main/resources/templates/`): `/login` (también `/`), `/alumno`, `/instructor`, `/admin`. El login redirige según el rol; sin sesión, las páginas redirigen a `/login`; un rol distinto vuelve a su propio panel. Las URLs antiguas `*.html` redirigen a las nuevas. Fragmentos comunes en `templates/fragments/layout.html`.

Autenticación: el JWT viaja en la cookie `JWT_TOKEN` (HttpOnly, `Path=/`, `SameSite=Lax`; `Secure` con `app.cookie.secure=true` en HTTPS). Los endpoints `/api/**` también aceptan `Authorization: Bearer <token>` (útil para Postman) y responden JSON `401/403`. Cerrar sesión: botón «Salir» (`POST /logout`) o `POST /api/auth/logout`.
