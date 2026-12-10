-- Cierre de la práctica (CU-25, CU-28 a CU-31).
CREATE TABLE ampliacion (
    practica_id       BIGINT PRIMARY KEY REFERENCES practica (id),
    motivo            VARCHAR(1000) NOT NULL,
    fecha_solicitud   DATE          NOT NULL,
    estado            VARCHAR(20)   NOT NULL,
    resolucion        VARCHAR(1000),
    fecha_resolucion  DATE
);

CREATE TABLE cierre (
    practica_id        BIGINT PRIMARY KEY REFERENCES practica (id),
    expediente_id      BIGINT       NOT NULL REFERENCES expediente (id),
    numero_dictamen    VARCHAR(40)  NOT NULL,
    fecha_dictamen     DATE         NOT NULL,
    numero_constancia  VARCHAR(40),
    fecha_constancia   DATE
);

-- Carla (práctica 3): termina el 12/11/2026, así su plazo de 30 días vence el 12/12/2026 y en la demo
-- puede pedir la ampliación del Art. 30 (antes terminaba el 30/09 y el CU-31 la invalidaría).
UPDATE practica SET fecha_inicio = '2026-07-13', fecha_fin = '2026-11-12'
WHERE id = 3 AND NOT EXISTS (SELECT 1 FROM expediente WHERE practica_id = 3);
UPDATE plaza SET fecha_inicio = '2026-07-13', fecha_fin = '2026-11-12'
WHERE practica_id = 3 AND NOT EXISTS (SELECT 1 FROM expediente WHERE practica_id = 3);
UPDATE certificado SET fecha = '2026-11-12'
WHERE practica_id = 3 AND NOT EXISTS (SELECT 1 FROM expediente WHERE practica_id = 3);

-- Hugo: concluyó el 15/09/2026 y nunca presentó el informe; el temporizador (CU-31) la deja sin validez.
INSERT INTO estudiante_academico (usuario, nombre, codigo, ciclos_aprobados, creditos)
VALUES ('estudiante7.demo', 'Hugo Paredes', '2223110007', 10, 200);
INSERT INTO practica (id, estudiante_usuario, estudiante_nombre, codigo_estudiante, entidad, fecha_inicio, fecha_fin, horas, estado)
VALUES (5, 'estudiante7.demo', 'Hugo Paredes', '2223110007', 'Servicios Ejemplo S.A.C.', '2026-06-01', '2026-09-15', 300, 'CONCLUIDA');
INSERT INTO plaza (practica_id, ruc, razon_social, direccion, area, jefe_inmediato, fecha_inicio, fecha_fin, fecha_compromiso,
                   entidad_apta, tipo_documento, numero_documento, fecha_documento, fecha_ficha, docente_supervisor)
VALUES (5, '20512345675', 'Servicios Ejemplo S.A.C.', 'Av. Demo 555, Lima', 'Redes', 'Pablo Jefe', '2026-06-01', '2026-09-15',
        '2026-05-20', TRUE, 'CONVENIO', 'CV-005-2026', '2026-05-22', '2026-05-25', 'docente2.demo');
INSERT INTO certificado (practica_id, fecha, horas, desempeno, firmante) VALUES (5, '2026-09-15', 300, 'Bueno', 'Pablo Jefe');
