-- Prácticas preprofesionales (resumen necesario para el informe final, CU-23).
CREATE TABLE practica (
    id                  BIGINT PRIMARY KEY,
    estudiante_usuario  VARCHAR(100) NOT NULL UNIQUE,
    estudiante_nombre   VARCHAR(150) NOT NULL,
    codigo_estudiante   VARCHAR(20)  NOT NULL,
    entidad             VARCHAR(200) NOT NULL,
    fecha_inicio        DATE         NOT NULL,
    fecha_fin           DATE         NOT NULL,
    horas               INT          NOT NULL,
    estado              VARCHAR(20)  NOT NULL
);

-- Docentes que el Presidente puede asignar como revisores (CU-40).
CREATE TABLE docente (
    usuario  VARCHAR(100) PRIMARY KEY,
    nombre   VARCHAR(150) NOT NULL
);
