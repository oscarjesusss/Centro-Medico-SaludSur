-- =====================================================================
-- SaludSur - Script de base de datos (MySQL 8.0.16+ o MariaDB 10.4+ / XAMPP)
-- Basado en el modelo hecho en Oracle SQL Developer Data Modeler (DDL terminado_sisi.ddl).
-- Mismas tablas, columnas y restricciones; los tipos se adaptan a MySQL:
--   NUMBER(n) -> INT / TINYINT | VARCHAR2 -> VARCHAR | cita_hora VARCHAR2(10) -> TIME
--   s_nombre (segundo nombre) es opcional (NULL), igual que en el MER.
--   discriminador CHAR(1) (valores C, E, P). Los triggers del arco de Oracle se reescriben para MySQL.
-- Orden: DROP (hijas primero) -> CREATE (padres primero) -> INSERT -> COMMIT
-- =====================================================================
DROP DATABASE IF EXISTS saludsur;
CREATE DATABASE saludsur CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE saludsur;

DROP TABLE IF EXISTS EXAMEN_LABORATORIO;
DROP TABLE IF EXISTS PROCEDIMIENTO_DENTAL;
DROP TABLE IF EXISTS CONSULTA;
DROP TABLE IF EXISTS ATENCION;
DROP TABLE IF EXISTS PACIENTE;
DROP TABLE IF EXISTS PREVISION;

-- ---------------------------------------------------------------------
-- Tablas padre
-- ---------------------------------------------------------------------
CREATE TABLE PREVISION (
    id_prevision     TINYINT     NOT NULL,
    nombre_prevision VARCHAR(25) NOT NULL,
    descuento        TINYINT     NOT NULL,
    CONSTRAINT PREVISION_PK PRIMARY KEY (id_prevision),
    CONSTRAINT PREVISION_nombre_prevision_UN UNIQUE (nombre_prevision),
    CONSTRAINT PREVISION_DESCUENTO_CHK CHECK (descuento BETWEEN 0 AND 100)
) ENGINE = InnoDB;

CREATE TABLE PACIENTE (
    rut                    INT         NOT NULL,
    dv                     CHAR(1)     NOT NULL,
    p_nombre               VARCHAR(25) NOT NULL,
    s_nombre               VARCHAR(25) NULL,
    ap_paterno             VARCHAR(25) NOT NULL,
    ap_materno             VARCHAR(25) NOT NULL,
    telefono               INT         NOT NULL,
    PREVISION_id_prevision TINYINT     NOT NULL,
    CONSTRAINT PACIENTE_PK PRIMARY KEY (rut),
    CONSTRAINT PACIENTE_telefono_UN UNIQUE (telefono),
    CONSTRAINT PACIENTE_PREVISION_FK FOREIGN KEY (PREVISION_id_prevision) REFERENCES PREVISION (id_prevision),
    CONSTRAINT PACIENTE_RUT_CHK CHECK (rut BETWEEN 1000000 AND 99999999),
    CONSTRAINT PACIENTE_DV_CHK CHECK (dv IN ('0','1','2','3','4','5','6','7','8','9','K')),
    CONSTRAINT PACIENTE_TELEFONO_CHK CHECK (telefono BETWEEN 100000000 AND 999999999)
) ENGINE = InnoDB;

-- Supertipo: datos comunes de toda atencion.
-- discriminador: C = consulta, P = procedimiento dental, E = examen de laboratorio
CREATE TABLE ATENCION (
    folio         CHAR(7)     NOT NULL,
    discriminador CHAR(1)     NOT NULL,
    fecha_cita    DATE        NOT NULL,
    cita_hora     TIME        NOT NULL,
    estado        VARCHAR(25) NOT NULL DEFAULT 'AGENDADA',
    PACIENTE_rut  INT         NOT NULL,
    CONSTRAINT ATENCION_PK PRIMARY KEY (folio),
    CONSTRAINT ATENCION_PACIENTE_FK FOREIGN KEY (PACIENTE_rut) REFERENCES PACIENTE (rut),
    CONSTRAINT ATENCION_DISCRIMINADOR_CHK CHECK (discriminador IN ('C', 'E', 'P')),
    CONSTRAINT ATENCION_ESTADO_CHK CHECK (estado IN ('AGENDADA', 'EN_ATENCION', 'EN_ESPERA', 'FINALIZADA')),
    CONSTRAINT ATENCION_FOLIO_CHK CHECK (folio REGEXP '^(CG|PD|EL)-[0-9]{4}$'),
    CONSTRAINT ATENCION_FOLIO_TIPO_CHK CHECK (
        (discriminador = 'C' AND folio LIKE 'CG-%') OR
        (discriminador = 'P' AND folio LIKE 'PD-%') OR
        (discriminador = 'E' AND folio LIKE 'EL-%')),
    CONSTRAINT ATENCION_HORA_CHK CHECK (cita_hora BETWEEN '08:00:00' AND '20:00:00'),
    INDEX ATENCION_PACIENTE_IDX (PACIENTE_rut)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Subtipos: heredan el folio y solo contienen los datos propios del tipo
-- ---------------------------------------------------------------------
CREATE TABLE CONSULTA (
    folio        CHAR(7)     NOT NULL,
    especialidad VARCHAR(25) NOT NULL,
    receta       CHAR(1)     NOT NULL,
    CONSTRAINT CONSULTA_PK PRIMARY KEY (folio),
    CONSTRAINT CONSULTA_ATENCION_FK FOREIGN KEY (folio) REFERENCES ATENCION (folio) ON DELETE CASCADE,
    CONSTRAINT CONSULTA_ESPECIALIDAD_CHK CHECK (especialidad IN ('CARDIOLOGIA', 'DERMATOLOGIA', 'MEDICINA_GENERAL', 'PEDIATRIA')),
    CONSTRAINT CONSULTA_RECETA_CHK CHECK (receta IN ('N', 'S'))
) ENGINE = InnoDB;

CREATE TABLE PROCEDIMIENTO_DENTAL (
    folio              CHAR(7)    NOT NULL,
    pieza_dental       TINYINT    NOT NULL,
    requiere_anestesia CHAR(1)    NOT NULL,
    CONSTRAINT PROCEDIMIENTO_DENTAL_PK PRIMARY KEY (folio),
    CONSTRAINT PROCEDIMIENTO_DENTAL_ATENCION_FK FOREIGN KEY (folio) REFERENCES ATENCION (folio) ON DELETE CASCADE,
    CONSTRAINT PROCEDIMIENTO_PIEZA_CHK CHECK (pieza_dental BETWEEN 11 AND 48),
    CONSTRAINT PROCEDIMIENTO_ANESTESIA_CHK CHECK (requiere_anestesia IN ('N', 'S'))
) ENGINE = InnoDB;

CREATE TABLE EXAMEN_LABORATORIO (
    folio          CHAR(7)     NOT NULL,
    tipo_muestra   VARCHAR(25) NOT NULL,
    requiere_ayuno CHAR(1)     NOT NULL,
    CONSTRAINT EXAMEN_LABORATORIO_PK PRIMARY KEY (folio),
    CONSTRAINT EXAMEN_LABORATORIO_ATENCION_FK FOREIGN KEY (folio) REFERENCES ATENCION (folio) ON DELETE CASCADE,
    CONSTRAINT EXAMEN_TIPO_CHK CHECK (tipo_muestra IN ('IMAGEN', 'ORINA', 'SANGRE')),
    CONSTRAINT EXAMEN_AYUNO_CHK CHECK (requiere_ayuno IN ('N', 'S'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Arco excluyente (equivalente MySQL de los triggers ARC_* que genera Data Modeler):
-- cada subtipo solo puede enlazarse con una atencion cuyo discriminador corresponda.
-- ---------------------------------------------------------------------
DELIMITER $$

CREATE TRIGGER ARC_CONSULTA_BI BEFORE INSERT ON CONSULTA FOR EACH ROW
BEGIN
    IF (SELECT discriminador FROM ATENCION WHERE folio = NEW.folio) <> 'C' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Arco: la atencion no es una consulta (discriminador distinto de C)';
    END IF;
END$$

CREATE TRIGGER ARC_CONSULTA_BU BEFORE UPDATE ON CONSULTA FOR EACH ROW
BEGIN
    IF (SELECT discriminador FROM ATENCION WHERE folio = NEW.folio) <> 'C' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Arco: la atencion no es una consulta (discriminador distinto de C)';
    END IF;
END$$

CREATE TRIGGER ARC_PROCEDIMIENTO_BI BEFORE INSERT ON PROCEDIMIENTO_DENTAL FOR EACH ROW
BEGIN
    IF (SELECT discriminador FROM ATENCION WHERE folio = NEW.folio) <> 'P' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Arco: la atencion no es un procedimiento dental (discriminador distinto de P)';
    END IF;
END$$

CREATE TRIGGER ARC_PROCEDIMIENTO_BU BEFORE UPDATE ON PROCEDIMIENTO_DENTAL FOR EACH ROW
BEGIN
    IF (SELECT discriminador FROM ATENCION WHERE folio = NEW.folio) <> 'P' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Arco: la atencion no es un procedimiento dental (discriminador distinto de P)';
    END IF;
END$$

CREATE TRIGGER ARC_EXAMEN_BI BEFORE INSERT ON EXAMEN_LABORATORIO FOR EACH ROW
BEGIN
    IF (SELECT discriminador FROM ATENCION WHERE folio = NEW.folio) <> 'E' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Arco: la atencion no es un examen de laboratorio (discriminador distinto de E)';
    END IF;
END$$

CREATE TRIGGER ARC_EXAMEN_BU BEFORE UPDATE ON EXAMEN_LABORATORIO FOR EACH ROW
BEGIN
    IF (SELECT discriminador FROM ATENCION WHERE folio = NEW.folio) <> 'E' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Arco: la atencion no es un examen de laboratorio (discriminador distinto de E)';
    END IF;
END$$

DELIMITER ;

-- ---------------------------------------------------------------------
-- Datos ficticios (los RUT tienen digito verificador valido).
-- Orden de INSERT: primero las tablas padre, luego las hijas.
-- ---------------------------------------------------------------------
INSERT INTO PREVISION (id_prevision, nombre_prevision, descuento) VALUES
    (1, 'FONASA',     40),
    (2, 'ISAPRE',     25),
    (3, 'PARTICULAR',  0);

INSERT INTO PACIENTE (rut, dv, p_nombre, s_nombre, ap_paterno, ap_materno, telefono, PREVISION_id_prevision) VALUES
    (12345678, '5', 'Camila',    'Andrea',  'Rojas',   'Soto',      912345678, 1),
    (9876543,  '3', 'Luis',      NULL,      'Fuentes', 'Maldonado', 987654321, 2),
    (15432109, '8', 'Marcela',   NULL,      'Andrade', 'Vega',      956781234, 3),
    (20111222, '2', 'Valentina', 'Isabel',  'Paredes', 'Cruz',      945671230, 1),
    (7654321,  '6', 'Jorge',     'Ignacio', 'Muñoz',   'Lagos',     934561278, 2);

INSERT INTO ATENCION (folio, discriminador, fecha_cita, cita_hora, estado, PACIENTE_rut) VALUES
    ('CG-0001', 'C', '2026-12-14', '09:00:00', 'AGENDADA',    12345678),
    ('PD-0001', 'P', '2026-12-14', '10:30:00', 'EN_ESPERA',   12345678),
    ('EL-0001', 'E', '2026-12-15', '08:00:00', 'AGENDADA',    12345678),
    ('CG-0002', 'C', '2026-12-14', '11:00:00', 'EN_ATENCION', 9876543),
    ('EL-0002', 'E', '2026-12-16', '08:30:00', 'AGENDADA',    9876543),
    ('PD-0002', 'P', '2026-12-15', '15:00:00', 'FINALIZADA',  15432109),
    ('CG-0003', 'C', '2026-12-17', '16:00:00', 'AGENDADA',    20111222),
    ('EL-0003', 'E', '2026-12-10', '09:30:00', 'FINALIZADA',  7654321);

INSERT INTO CONSULTA (folio, especialidad, receta) VALUES
    ('CG-0001', 'MEDICINA_GENERAL', 'N'),
    ('CG-0002', 'CARDIOLOGIA',      'S'),
    ('CG-0003', 'PEDIATRIA',        'N');

INSERT INTO PROCEDIMIENTO_DENTAL (folio, pieza_dental, requiere_anestesia) VALUES
    ('PD-0001', 36, 'S'),
    ('PD-0002', 21, 'N');

INSERT INTO EXAMEN_LABORATORIO (folio, tipo_muestra, requiere_ayuno) VALUES
    ('EL-0001', 'SANGRE', 'S'),
    ('EL-0002', 'ORINA',  'N'),
    ('EL-0003', 'IMAGEN', 'N');

COMMIT;
