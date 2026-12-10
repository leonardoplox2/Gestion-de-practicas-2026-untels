-- Plaza, verificación de la entidad y formalización (CU-08 a CU-12, CU-14, CU-15).
CREATE TABLE plaza (
    practica_id         BIGINT PRIMARY KEY REFERENCES practica (id),
    ruc                 CHAR(11)     NOT NULL,
    razon_social        VARCHAR(200) NOT NULL,
    direccion           VARCHAR(250),
    area                VARCHAR(150) NOT NULL,
    jefe_inmediato      VARCHAR(150) NOT NULL,
    fecha_inicio        DATE         NOT NULL,
    fecha_fin           DATE         NOT NULL,
    trabajo_actual      BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_compromiso    DATE,
    entidad_apta        BOOLEAN,
    motivo_rechazo      VARCHAR(500),
    tipo_documento      VARCHAR(20),
    numero_documento    VARCHAR(60),
    fecha_documento     DATE,
    fecha_ficha         DATE,
    docente_supervisor  VARCHAR(100) REFERENCES docente (usuario)
);
CREATE INDEX plaza_ruc ON plaza (ruc);

-- Usuarios con rol ENTIDAD y la entidad (RUC) que representan.
CREATE TABLE usuario_entidad (
    usuario  VARCHAR(100) PRIMARY KEY,
    ruc      CHAR(11)     NOT NULL
);
INSERT INTO usuario_entidad (usuario, ruc) VALUES ('entidad.demo', '20601234567');

-- Las prácticas de demostración ya formalizadas (datos ficticios).
INSERT INTO plaza (practica_id, ruc, razon_social, direccion, area, jefe_inmediato, fecha_inicio, fecha_fin,
                   fecha_compromiso, entidad_apta, tipo_documento, numero_documento, fecha_documento, fecha_ficha,
                   docente_supervisor)
SELECT p.id, v.ruc, p.entidad, v.direccion, v.area, v.jefe, p.fecha_inicio, p.fecha_fin,
       p.fecha_inicio - 10, TRUE, 'CONVENIO', v.convenio, p.fecha_inicio - 7, p.fecha_inicio - 5, 'docente.demo'
FROM practica p JOIN (VALUES
    (1, '20512345671', 'Av. Ejemplo 123, Lima', 'Tecnologías de la información', 'Luis Jefe', 'CV-014-2026'),
    (2, '20512345672', 'Jr. Muestra 456, Lima', 'Sistemas', 'María Jefa', 'CV-021-2026'),
    (3, '20512345673', 'Av. Prueba 789, Lima', 'Soporte técnico', 'Jorge Jefe', 'CV-009-2026'),
    (4, '20601234567', 'Av. Central 321, Villa El Salvador', 'Desarrollo web', 'Rosa Jefa', 'CV-030-2026')
) AS v (id, ruc, direccion, area, jefe, convenio) ON v.id = p.id;
