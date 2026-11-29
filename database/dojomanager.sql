-- =====================================================
--  DojoManager - Script de base de datos (MySQL / MariaDB)
--  Importar desde phpMyAdmin (pestaña "Importar")
-- =====================================================
CREATE DATABASE IF NOT EXISTS dojomanager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE dojomanager;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS usuarios, pagos, examenes_grado, asistencias, inscripciones, clases, alumnos, instructores;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE instructores (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  especialidad VARCHAR(100),
  contacto VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE alumnos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  fecha_nacimiento DATE,
  cinturon_actual VARCHAR(30) NOT NULL DEFAULT 'Blanco',
  instructor_id BIGINT,
  CONSTRAINT fk_alumno_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id)
) ENGINE=InnoDB;

CREATE TABLE clases (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  fecha DATE NOT NULL,
  hora TIME NOT NULL,
  tema_entrenamiento VARCHAR(150),
  instructor_id BIGINT NOT NULL,
  CONSTRAINT fk_clase_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id)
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
CREATE TABLE usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  rol VARCHAR(15) NOT NULL,                              -- INSTRUCTOR / ALUMNO
  alumno_id BIGINT NULL,
  instructor_id BIGINT NULL,
  CONSTRAINT fk_user_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id) ON DELETE CASCADE,
  CONSTRAINT fk_user_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ================= DATOS DE EJEMPLO =================
INSERT INTO instructores (nombre, especialidad, contacto) VALUES
 ('Sensei Carlos Ramírez', 'Karate Shotokan', '3001234567');

INSERT INTO alumnos (nombre, fecha_nacimiento, cinturon_actual, instructor_id) VALUES
 ('Juan Pérez',   '2008-03-15', 'Blanco',   1),
 ('María Gómez',  '2006-07-22', 'Amarillo', 1),
 ('Andrés Torres','2005-11-02', 'Naranja',  1);

INSERT INTO clases (fecha, hora, tema_entrenamiento, instructor_id) VALUES
 (CURDATE(),                          '18:00:00', 'Kata y técnica básica', 1),
 (DATE_SUB(CURDATE(), INTERVAL 2 DAY),'18:00:00', 'Kumite (combate)',      1),
 (DATE_SUB(CURDATE(), INTERVAL 4 DAY),'18:00:00', 'Acondicionamiento',     1);

INSERT INTO inscripciones (clase_id, alumno_id)
SELECT c.id, a.id FROM clases c CROSS JOIN alumnos a;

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
