-- Generado por Oracle SQL Developer Data Modeler 24.3.1.351.0831
--   en:        2026-12-08 21:47:34 CLST
--   sitio:      Oracle Database 21c
--   tipo:      Oracle Database 21c



-- predefined type, no DDL - MDSYS.SDO_GEOMETRY

-- predefined type, no DDL - XMLTYPE

CREATE TABLE ATENCION 
    ( 
     folio         CHAR (7)  NOT NULL , 
     discriminador CHAR (1)  NOT NULL , 
     fecha_cita    DATE  NOT NULL , 
     cita_hora     VARCHAR2 (10)  NOT NULL , 
     estado        VARCHAR2 (25)  NOT NULL , 
     PACIENTE_rut  NUMBER (8)  NOT NULL 
    ) 
    LOGGING 
;

ALTER TABLE ATENCION 
    ADD CONSTRAINT ATENCION_DISCRIMINADOR_CHK 
    CHECK (discriminador IN ('C', 'E', 'P')) 
;

ALTER TABLE ATENCION 
    ADD CONSTRAINT ATENCION_ESTADO_CHK 
    CHECK (estado IN ('AGENDADA', 'EN_ATENCION', 'EN_ESPERA', 'FINALIZADA')) 
;

ALTER TABLE ATENCION 
    ADD CONSTRAINT ATENCION_PK PRIMARY KEY ( folio ) ;

CREATE TABLE CONSULTA 
    ( 
     folio        CHAR (7)  NOT NULL , 
     especialidad VARCHAR2 (25)  NOT NULL , 
     receta       CHAR (1)  NOT NULL 
    ) 
    LOGGING 
;

ALTER TABLE CONSULTA 
    ADD CONSTRAINT CONSULTA_ESPECIALIDAD_CHK 
    CHECK (especialidad IN ('CARDIOLOGIA', 'DERMATOLOGIA', 'MEDICINA_GENERAL', 'PEDIATRIA')) 
;

ALTER TABLE CONSULTA 
    ADD CONSTRAINT CONSULTA_RECETA_CHK 
    CHECK (receta IN ('N', 'S')) 
;

ALTER TABLE CONSULTA 
    ADD CONSTRAINT CONSULTA_PK PRIMARY KEY ( folio ) ;

CREATE TABLE EXAMEN_LABORATORIO 
    ( 
     folio          CHAR (7)  NOT NULL , 
     tipo_muestra   VARCHAR2 (25)  NOT NULL , 
     requiere_ayuno CHAR (1)  NOT NULL 
    ) 
    LOGGING 
;

ALTER TABLE EXAMEN_LABORATORIO 
    ADD CONSTRAINT EXAMEN_TIPO_CHK 
    CHECK (tipo_muestra IN ('IMAGEN', 'ORINA', 'SANGRE')) 
;

ALTER TABLE EXAMEN_LABORATORIO 
    ADD CONSTRAINT EXAMEN_AYUNO_CHK 
    CHECK (requiere_ayuno IN ('N', 'S')) 
;

ALTER TABLE EXAMEN_LABORATORIO 
    ADD CONSTRAINT EXAMEN_LABORATORIO_PK PRIMARY KEY ( folio ) ;

CREATE TABLE PACIENTE 
    ( 
     rut                    NUMBER (8)  NOT NULL , 
     dv                     CHAR (1)  NOT NULL , 
     p_nombre               VARCHAR2 (25)  NOT NULL , 
     s_nombre               VARCHAR2 (25) , 
     ap_paterno             VARCHAR2 (25)  NOT NULL , 
     ap_materno             VARCHAR2 (25)  NOT NULL , 
     telefono               NUMBER (9)  NOT NULL , 
     PREVISION_id_prevision NUMBER (3)  NOT NULL 
    ) 
    LOGGING 
;

ALTER TABLE PACIENTE 
    ADD CONSTRAINT PACIENTE_DV_CHK 
    CHECK (dv IN ('0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'K')) 
;

ALTER TABLE PACIENTE 
    ADD CONSTRAINT PACIENTE_PK PRIMARY KEY ( rut ) ;

ALTER TABLE PACIENTE 
    ADD CONSTRAINT PACIENTE_telefono_UN UNIQUE ( telefono ) ;

CREATE TABLE PREVISION 
    ( 
     id_prevision     NUMBER (3)  NOT NULL , 
     nombre_prevision VARCHAR2 (25)  NOT NULL , 
     descuento        NUMBER (3)  NOT NULL 
    ) 
    LOGGING 
;

ALTER TABLE PREVISION 
    ADD CONSTRAINT PREVISION_PK PRIMARY KEY ( id_prevision ) ;

ALTER TABLE PREVISION 
    ADD CONSTRAINT PREVISION_nombre_prevision_UN UNIQUE ( nombre_prevision ) ;

CREATE TABLE PROCEDIMIENTO_DENTAL 
    ( 
     folio              CHAR (7)  NOT NULL , 
     pieza_dental       NUMBER (3)  NOT NULL , 
     requiere_anestesia CHAR (1)  NOT NULL 
    ) 
    LOGGING 
;

ALTER TABLE PROCEDIMIENTO_DENTAL 
    ADD CONSTRAINT PROCEDIMIENTO_PIEZA_CHK 
    CHECK (pieza_dental BETWEEN 11 AND 48) 
;

ALTER TABLE PROCEDIMIENTO_DENTAL 
    ADD CONSTRAINT PROCEDIMIENTO_ANESTESIA_CHK 
    CHECK (requiere_anestesia IN ('N', 'S')) 
;

ALTER TABLE PROCEDIMIENTO_DENTAL 
    ADD CONSTRAINT PROCEDIMIENTO_DENTAL_PK PRIMARY KEY ( folio ) ;

ALTER TABLE ATENCION 
    ADD CONSTRAINT ATENCION_PACIENTE_FK FOREIGN KEY 
    ( 
     PACIENTE_rut
    ) 
    REFERENCES PACIENTE 
    ( 
     rut
    ) 
    NOT DEFERRABLE 
;

ALTER TABLE CONSULTA 
    ADD CONSTRAINT CONSULTA_ATENCION_FK FOREIGN KEY 
    ( 
     folio
    ) 
    REFERENCES ATENCION 
    ( 
     folio
    ) 
    NOT DEFERRABLE 
;

ALTER TABLE EXAMEN_LABORATORIO 
    ADD CONSTRAINT EXAMEN_LABORATORIO_ATENCION_FK FOREIGN KEY 
    ( 
     folio
    ) 
    REFERENCES ATENCION 
    ( 
     folio
    ) 
    NOT DEFERRABLE 
;

ALTER TABLE PACIENTE 
    ADD CONSTRAINT PACIENTE_PREVISION_FK FOREIGN KEY 
    ( 
     PREVISION_id_prevision
    ) 
    REFERENCES PREVISION 
    ( 
     id_prevision
    ) 
    NOT DEFERRABLE 
;

ALTER TABLE PROCEDIMIENTO_DENTAL 
    ADD CONSTRAINT PROCEDIMIENTO_DENTAL_ATENCION_FK FOREIGN KEY 
    ( 
     folio
    ) 
    REFERENCES ATENCION 
    ( 
     folio
    ) 
    NOT DEFERRABLE 
;

CREATE OR REPLACE TRIGGER ARC_FKArc_PROCEDIMIENTO_DENTAL 
BEFORE INSERT OR UPDATE OF folio 
ON PROCEDIMIENTO_DENTAL 
FOR EACH ROW 
DECLARE 
    d CHAR (1); 
BEGIN 
    SELECT A.discriminador INTO d 
    FROM ATENCION A 
    WHERE A.folio = :new.folio; 
    IF (d IS NULL OR d <> 'P') THEN 
        raise_application_error(-20223,'FK PROCEDIMIENTO_DENTAL_ATENCION_FK in Table PROCEDIMIENTO_DENTAL violates Arc constraint on Table ATENCION - discriminator column discriminador doesn''t have value ''P'''); 
    END IF; 
    EXCEPTION 
    WHEN NO_DATA_FOUND THEN 
        NULL; 
    WHEN OTHERS THEN 
        RAISE; 
END; 
/

CREATE OR REPLACE TRIGGER ARC_FKArc_2_EXAMEN_LABORATORIO 
BEFORE INSERT OR UPDATE OF folio 
ON EXAMEN_LABORATORIO 
FOR EACH ROW 
DECLARE 
    d CHAR (1); 
BEGIN 
    SELECT A.discriminador INTO d 
    FROM ATENCION A 
    WHERE A.folio = :new.folio; 
    IF (d IS NULL OR d <> 'E') THEN 
        raise_application_error(-20223,'FK EXAMEN_LABORATORIO_ATENCION_FK in Table EXAMEN_LABORATORIO violates Arc constraint on Table ATENCION - discriminator column discriminador doesn''t have value ''E'''); 
    END IF; 
    EXCEPTION 
    WHEN NO_DATA_FOUND THEN 
        NULL; 
    WHEN OTHERS THEN 
        RAISE; 
END; 
/

CREATE OR REPLACE TRIGGER ARC_FKArc_2_CONSULTA 
BEFORE INSERT OR UPDATE OF folio 
ON CONSULTA 
FOR EACH ROW 
DECLARE 
    d CHAR (1); 
BEGIN 
    SELECT A.discriminador INTO d 
    FROM ATENCION A 
    WHERE A.folio = :new.folio; 
    IF (d IS NULL OR d <> 'C') THEN 
        raise_application_error(-20223,'FK CONSULTA_ATENCION_FK in Table CONSULTA violates Arc constraint on Table ATENCION - discriminator column discriminador doesn''t have value ''C'''); 
    END IF; 
    EXCEPTION 
    WHEN NO_DATA_FOUND THEN 
        NULL; 
    WHEN OTHERS THEN 
        RAISE; 
END; 
/



-- Informe de Resumen de Oracle SQL Developer Data Modeler: 
-- 
-- CREATE TABLE                             6
-- CREATE INDEX                             0
-- ALTER TABLE                             22
-- CREATE VIEW                              0
-- ALTER VIEW                               0
-- CREATE PACKAGE                           0
-- CREATE PACKAGE BODY                      0
-- CREATE PROCEDURE                         0
-- CREATE FUNCTION                          0
-- CREATE TRIGGER                           3
-- ALTER TRIGGER                            0
-- CREATE COLLECTION TYPE                   0
-- CREATE STRUCTURED TYPE                   0
-- CREATE STRUCTURED TYPE BODY              0
-- CREATE CLUSTER                           0
-- CREATE CONTEXT                           0
-- CREATE DATABASE                          0
-- CREATE DIMENSION                         0
-- CREATE DIRECTORY                         0
-- CREATE DISK GROUP                        0
-- CREATE ROLE                              0
-- CREATE ROLLBACK SEGMENT                  0
-- CREATE SEQUENCE                          0
-- CREATE MATERIALIZED VIEW                 0
-- CREATE MATERIALIZED VIEW LOG             0
-- CREATE SYNONYM                           0
-- CREATE TABLESPACE                        0
-- CREATE USER                              0
-- 
-- DROP TABLESPACE                          0
-- DROP DATABASE                            0
-- 
-- REDACTION POLICY                         0
-- 
-- ORDS DROP SCHEMA                         0
-- ORDS ENABLE SCHEMA                       0
-- ORDS ENABLE OBJECT                       0
-- 
-- ERRORS                                   0
-- WARNINGS                                 0
