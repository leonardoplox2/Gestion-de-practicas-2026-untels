-- Datos de demostración (no hay conexión con el sistema académico real). Usuarios = realm sgpp de Keycloak.
INSERT INTO practica (id, estudiante_usuario, estudiante_nombre, codigo_estudiante, entidad, fecha_inicio, fecha_fin, horas, estado)
VALUES (1, 'estudiante.demo', 'Ana Estudiante', '2223110001', 'Empresa Demo S.A.C.', '2026-06-01', '2026-09-01', 300, 'CONCLUIDA');

INSERT INTO docente (usuario, nombre) VALUES
    ('docente.demo', 'Diana Docente'),
    ('presidente.demo', 'Pedro Presidente');
