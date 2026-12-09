-- Expediente del informe final (CU-23, CU-39) y sus archivos PDF.
CREATE TABLE expediente (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    practica_id         BIGINT       NOT NULL REFERENCES practica (id),
    estudiante_usuario  VARCHAR(100) NOT NULL,
    estado              VARCHAR(30)  NOT NULL,
    fecha_presentacion  DATE         NOT NULL,
    fuera_de_plazo      BOOLEAN      NOT NULL,
    docente_revisor     VARCHAR(100) REFERENCES docente (usuario)
);
CREATE INDEX ix_expediente_estado ON expediente (estado);

CREATE TABLE archivo_expediente (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    expediente_id  BIGINT       NOT NULL REFERENCES expediente (id),
    tipo           VARCHAR(30)  NOT NULL,
    nombre         VARCHAR(255) NOT NULL,
    contenido      BYTEA        NOT NULL
);

-- Demo: la práctica termina el 27-nov-2026 para que el informe de la demo quede dentro del plazo de 30 días.
UPDATE practica SET fecha_inicio = '2026-08-27', fecha_fin = '2026-11-27' WHERE estudiante_usuario = 'estudiante.demo';
