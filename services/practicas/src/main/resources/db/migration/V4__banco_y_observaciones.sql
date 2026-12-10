-- Banco de observaciones v1 (CU-44): docs/requisitos/plantilla-informe-evaluacion.md
CREATE TABLE criterio (
    codigo            VARCHAR(10)  PRIMARY KEY,
    seccion           VARCHAR(100) NOT NULL,
    criterio          VARCHAR(300) NOT NULL,
    observacion_tipo  VARCHAR(300) NOT NULL,
    orden             INT          NOT NULL,
    vigente           BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO criterio (codigo, seccion, criterio, observacion_tipo, orden) VALUES
('OBS-01', 'Estructura', 'Tiene todas las secciones del F-06 en el orden indicado', 'Faltan secciones obligatorias del informe', 1),
('OBS-02', 'Formato', 'Arial 11, interlineado 1,5, márgenes de 2,54 cm', 'El formato no cumple lo indicado en el F-06', 2),
('OBS-03', 'Introducción', 'Presenta la práctica, su objetivo y el periodo', 'La introducción no indica el objetivo o el periodo de la práctica', 3),
('OBS-04', 'Información general de la entidad', 'Razón social, RUC, ubicación, rubro', 'Falta la razón social o los datos de la entidad', 4),
('OBS-05', 'Misión, visión y valores de la organización', 'Están presentes y son de la entidad', 'Los valores de la organización están ausentes', 5),
('OBS-06', 'Alcance y limitaciones', 'Delimita qué se hizo y explica las restricciones', 'El alcance no explica las limitaciones o restricciones internas', 6),
('OBS-07', 'Descripción de actividades', 'Actividades con fechas y horas, coherentes con las horas registradas', 'Las actividades no coinciden con las horas registradas', 7),
('OBS-08', 'Cálculos o desarrollo técnico', 'Los cálculos están completos y sustentados', 'Los cálculos no tienen sustento o están incompletos', 8),
('OBS-09', 'Resultados y evidencias', 'Hay evidencias (capturas, documentos) por cada resultado', 'Faltan evidencias de los resultados', 9),
('OBS-10', 'Conclusiones y recomendaciones', 'Se derivan de las actividades realizadas', 'Las conclusiones no se relacionan con las actividades', 10),
('OBS-11', 'Anexos', 'Certificado F-05 y formatos técnicos adjuntos', 'El anexo está ausente o incompleto', 11),
('OBS-12', 'Declaración jurada', 'Firmada y con datos del estudiante', 'Falta la declaración jurada o no está firmada', 12);

-- Borrador del informe de evaluación (CU-41) que luego ajusta el docente (CU-42).
CREATE TABLE observacion (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    expediente_id    BIGINT        NOT NULL REFERENCES expediente (id),
    numero           INT           NOT NULL,
    codigo_criterio  VARCHAR(10)   REFERENCES criterio (codigo),
    seccion          VARCHAR(100)  NOT NULL,
    estado           VARCHAR(20)   NOT NULL,
    texto            VARCHAR(2000) NOT NULL,
    origen           VARCHAR(20)   NOT NULL,
    generado_por     VARCHAR(100)
);
CREATE INDEX ix_observacion_expediente ON observacion (expediente_id);
