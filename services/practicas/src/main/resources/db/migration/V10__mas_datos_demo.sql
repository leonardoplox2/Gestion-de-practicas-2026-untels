-- Más escenarios para la demo (datos ficticios; usuarios en el realm sgpp de Keycloak, clave demo).
INSERT INTO practica (id, estudiante_usuario, estudiante_nombre, codigo_estudiante, entidad, fecha_inicio, fecha_fin, horas, estado) VALUES
    -- Informe completo: la IA debería marcar casi todo conforme.
    (2, 'estudiante2.demo', 'Bruno Quispe', '2223110002', 'Distribuidora Ejemplo S.A.C.', '2026-08-17', '2026-11-30', 300, 'CONCLUIDA'),
    -- Terminó hace más de 30 días: el expediente queda marcado fuera de plazo (Art. 29).
    (3, 'estudiante3.demo', 'Carla Mendoza', '2223110003', 'Constructora Ejemplo S.A.', '2026-06-01', '2026-09-30', 300, 'CONCLUIDA'),
    -- Práctica aún en curso: el sistema no le deja presentar el informe final.
    (4, 'estudiante4.demo', 'Diego Ramos', '2223110004', 'Tienda Ejemplo E.I.R.L.', '2026-10-01', '2027-01-15', 120, 'EN_CURSO');

INSERT INTO docente (usuario, nombre) VALUES ('docente2.demo', 'Marco Revisor');
