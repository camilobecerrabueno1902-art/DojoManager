-- =====================================================
--  DojoManager - Script de base de datos (MySQL / MariaDB)  v2
--  Importar desde phpMyAdmin (pestaña "Importar")
--  Novedades v2: tabla grupos, datos de contacto del alumno, rol ADMIN
--  ATENCIÓN: este script BORRA y recrea las tablas. Si ya tienes datos
--  que quieres conservar usa en su lugar  migracion_v2_grupos_admin.sql
-- =====================================================
CREATE DATABASE IF NOT EXISTS dojomanager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dojomanager;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS usuarios, pagos, examenes_grado, asistencias, inscripciones, clases, alumnos, grupos, instructores;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE instructores (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  especialidad VARCHAR(100),
  contacto VARCHAR(100)
) ENGINE=InnoDB;

-- Un instructor puede tener varios grupos
CREATE TABLE grupos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  horario VARCHAR(100),
  descripcion VARCHAR(255),
  instructor_id BIGINT NOT NULL,
  CONSTRAINT fk_grupo_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id)
) ENGINE=InnoDB;

-- El instructor de un alumno se deriva de su grupo (alumnos.grupo_id -> grupos.instructor_id)
CREATE TABLE alumnos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  fecha_nacimiento DATE,
  telefono VARCHAR(30),
  direccion VARCHAR(150),
  contacto_emergencia VARCHAR(120),
  cinturon_actual VARCHAR(30) NOT NULL DEFAULT 'Blanco',
  grupo_id BIGINT NULL,
  CONSTRAINT fk_alumno_grupo FOREIGN KEY (grupo_id) REFERENCES grupos(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- grupo_id es opcional: NULL = clase general para todos los grupos del instructor
CREATE TABLE clases (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  fecha DATE NOT NULL,
  hora TIME NOT NULL,
  tema_entrenamiento VARCHAR(150),
  instructor_id BIGINT NOT NULL,
  grupo_id BIGINT NULL,
  CONSTRAINT fk_clase_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id),
  CONSTRAINT fk_clase_grupo FOREIGN KEY (grupo_id) REFERENCES grupos(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE inscripciones (
  clase_id BIGINT NOT NULL,
  alumno_id BIGINT NOT NULL,
  PRIMARY KEY (clase_id, alumno_id),
  CONSTRAINT fk_insc_clase FOREIGN KEY (clase_id) REFERENCES clases(id) ON DELETE CASCADE,
  CONSTRAINT fk_insc_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE asistencias (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  alumno_id BIGINT NOT NULL,
  clase_id BIGINT NOT NULL,
  estado VARCHAR(10) NOT NULL,            -- PRESENTE / AUSENTE
  UNIQUE KEY uq_asistencia (alumno_id, clase_id),
  CONSTRAINT fk_asis_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id) ON DELETE CASCADE,
  CONSTRAINT fk_asis_clase FOREIGN KEY (clase_id) REFERENCES clases(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE examenes_grado (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  alumno_id BIGINT NOT NULL,
  cinturon_aspirado VARCHAR(30) NOT NULL,
  fecha_examen DATE NOT NULL,
  resultado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',   -- PENDIENTE / APROBADO / REPROBADO
  calificacion_tecnica DOUBLE NULL,
  CONSTRAINT fk_examen_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE pagos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  alumno_id BIGINT NOT NULL,
  mes INT NOT NULL,
  anio INT NOT NULL,
  monto DECIMAL(10,2) NOT NULL,
  fecha_vencimiento DATE NOT NULL,
  estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',      -- AL_DIA / PENDIENTE (VENCIDA se calcula por fecha)
  CONSTRAINT fk_pago_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Los usuarios se crean solos al arrancar la app Spring Boot (contraseñas con BCrypt)
-- rol = INSTRUCTOR (instructor_id) | ALUMNO (alumno_id) | ADMIN (ambos NULL)
CREATE TABLE usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  rol VARCHAR(15) NOT NULL,
  alumno_id BIGINT NULL,
  instructor_id BIGINT NULL,
  CONSTRAINT fk_user_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id) ON DELETE CASCADE,
  CONSTRAINT fk_user_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ================= DATOS DE EJEMPLO =================
INSERT INTO instructores (nombre, especialidad, contacto) VALUES
 ('Sensei Carlos Ramírez', 'Karate Shotokan', '3001234567');

INSERT INTO grupos (nombre, horario, descripcion, instructor_id) VALUES
 ('Grupo Tarde', 'Lun-Mié-Vie 18:00', 'Grupo juvenil, cinturones blanco a naranja', 1),
 ('Grupo Noche', 'Mar-Jue 19:30',     'Grupo avanzado',                            1);

INSERT INTO alumnos (nombre, fecha_nacimiento, telefono, direccion, contacto_emergencia, cinturon_actual, grupo_id) VALUES
 ('Juan Pérez',    '2008-03-15', '3101112233', 'Cra 27 # 10-15, Floridablanca', 'Marta Pérez (madre) 3109998877', 'Blanco',   1),
 ('María Gómez',   '2006-07-22', '3112223344', 'Calle 5 # 8-20, Floridablanca', 'Luis Gómez (padre) 3115556677',  'Amarillo', 1),
 ('Andrés Torres', '2005-11-02', '3123334455', 'Av. 12 # 3-40, Bucaramanga',    'Rosa Torres (madre) 3127778899','Naranja',  2);

-- Clase 1: solo Grupo Tarde. Clases 2 y 3: generales (grupo_id NULL = todos los grupos del instructor)
INSERT INTO clases (fecha, hora, tema_entrenamiento, instructor_id, grupo_id) VALUES
 (CURDATE(),                          '18:00:00', 'Kata y técnica básica', 1, 1),
 (DATE_SUB(CURDATE(), INTERVAL 2 DAY),'18:00:00', 'Kumite (combate)',      1, NULL),
 (DATE_SUB(CURDATE(), INTERVAL 4 DAY),'18:00:00', 'Acondicionamiento',     1, NULL);

INSERT INTO inscripciones (clase_id, alumno_id)
SELECT c.id, a.id FROM clases c JOIN alumnos a ON a.grupo_id = c.grupo_id WHERE c.grupo_id IS NOT NULL;
INSERT INTO inscripciones (clase_id, alumno_id)
SELECT c.id, a.id FROM clases c CROSS JOIN alumnos a WHERE c.grupo_id IS NULL;

INSERT INTO asistencias (alumno_id, clase_id, estado) VALUES
 (1, 2, 'PRESENTE'), (2, 2, 'PRESENTE'), (3, 2, 'AUSENTE'),
 (1, 3, 'PRESENTE'), (2, 3, 'AUSENTE'),  (3, 3, 'PRESENTE');

INSERT INTO examenes_grado (alumno_id, cinturon_aspirado, fecha_examen, resultado, calificacion_tecnica) VALUES
 (1, 'Amarillo', DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'PENDIENTE', NULL),
 (2, 'Amarillo', DATE_SUB(CURDATE(), INTERVAL 60 DAY), 'APROBADO', 4.5),
 (3, 'Naranja',  DATE_SUB(CURDATE(), INTERVAL 90 DAY), 'APROBADO', 4.2);

INSERT INTO pagos (alumno_id, mes, anio, monto, fecha_vencimiento, estado) VALUES
 (1, MONTH(CURDATE()), YEAR(CURDATE()), 80000, DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'AL_DIA'),
 (2, MONTH(CURDATE()), YEAR(CURDATE()), 80000, DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'PENDIENTE'),
 (3, MONTH(CURDATE()), YEAR(CURDATE()), 80000, DATE_SUB(CURDATE(), INTERVAL 5 DAY),  'PENDIENTE');
