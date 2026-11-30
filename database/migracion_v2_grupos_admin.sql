-- =====================================================
--  DojoManager - MIGRACIÓN v1 -> v2 (conserva los datos existentes)
--  Ejecutar UNA SOLA VEZ, con la aplicación detenida y ANTES de arrancar la v2.
--  Haz un respaldo antes (phpMyAdmin > Exportar).
--
--  Qué hace:
--   1. Crea la tabla grupos.
--   2. Amplía alumnos (telefono, direccion, contacto_emergencia, grupo_id).
--   3. Añade clases.grupo_id (opcional).
--   4. Crea un grupo por cada instructor y pasa a sus alumnos/clases a ese grupo.
--   5. Elimina alumnos.instructor_id (el instructor se deriva del grupo).
--  El usuario ADMIN lo crea el DataInitializer al arrancar la app.
-- =====================================================
USE dojomanager;

-- 1) Grupos
CREATE TABLE grupos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  horario VARCHAR(100),
  descripcion VARCHAR(255),
  instructor_id BIGINT NOT NULL,
  CONSTRAINT fk_grupo_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id)
) ENGINE=InnoDB;

-- 2) Alumnos: datos de contacto + grupo
ALTER TABLE alumnos
  ADD COLUMN telefono VARCHAR(30) NULL AFTER fecha_nacimiento,
  ADD COLUMN direccion VARCHAR(150) NULL AFTER telefono,
  ADD COLUMN contacto_emergencia VARCHAR(120) NULL AFTER direccion,
  ADD COLUMN grupo_id BIGINT NULL;

-- 3) Clases: grupo opcional
ALTER TABLE clases ADD COLUMN grupo_id BIGINT NULL;

-- 4) Un grupo inicial por instructor y reasignación de alumnos y clases
INSERT INTO grupos (nombre, horario, descripcion, instructor_id)
SELECT CONCAT('Grupo de ', nombre), NULL, 'Grupo creado automáticamente en la migración', id
FROM instructores;

UPDATE alumnos a JOIN grupos g ON g.instructor_id = a.instructor_id
   SET a.grupo_id = g.id;

UPDATE clases c JOIN grupos g ON g.instructor_id = c.instructor_id
   SET c.grupo_id = g.id;

-- 5) Claves foráneas nuevas y retiro de alumnos.instructor_id
ALTER TABLE alumnos
  ADD CONSTRAINT fk_alumno_grupo FOREIGN KEY (grupo_id) REFERENCES grupos(id) ON DELETE SET NULL;
ALTER TABLE clases
  ADD CONSTRAINT fk_clase_grupo FOREIGN KEY (grupo_id) REFERENCES grupos(id) ON DELETE SET NULL;

-- Si el nombre de la FK difiere en tu BD, consúltalo con:  SHOW CREATE TABLE alumnos;
ALTER TABLE alumnos DROP FOREIGN KEY fk_alumno_instructor;
ALTER TABLE alumnos DROP COLUMN instructor_id;

-- usuarios.rol ahora admite 'ADMIN' (VARCHAR: no requiere cambios de esquema;
-- con alumno_id = NULL e instructor_id = NULL).
