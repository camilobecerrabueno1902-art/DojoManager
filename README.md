# DojoManager
Sistema de control de alumnos, asistencias y grados para academia de artes marciales.

**Integrantes:** J. Thomas Becerra Lozano · Sara Nikolle Bueno Vera · Juan Camilo Becerra Bueno

## Tecnologías
Java 17 · Spring Boot 3.3 · Spring Security + JWT · Spring Data JPA · MySQL · HTML/CSS/JS responsive

## Arquitectura (multicapa)
`controller` → `service` → `repository` → `model` (+ `dto`, `security`, `config`)

## Ejecutar
1. Importar `database/dojomanager.sql` en phpMyAdmin (XAMPP con MySQL encendido).
2. Revisar usuario/contraseña de MySQL en `src/main/resources/application.properties`.
3. Run As → Spring Boot App y abrir http://localhost:8080

## Usuarios de prueba
| Rol | Usuario | Contraseña |
|---|---|---|
| Instructor | instructor | instructor123 |
| Alumno | alumno1 / alumno2 / alumno3 | alumno123 |

## Endpoints principales
- `POST /api/auth/login`
- Instructor: `GET/POST /api/instructor/clases`, `GET/POST /api/instructor/clases/{id}/asistencia`, `GET/POST /api/instructor/examenes`, `PUT /api/instructor/examenes/{id}/resultado`, `GET /api/instructor/alumnos`
- Alumno: `GET /api/alumno/perfil`, `/asistencia`, `/examenes`, `/pagos`

Todos los endpoints protegidos requieren `Authorization: Bearer <token>`.
