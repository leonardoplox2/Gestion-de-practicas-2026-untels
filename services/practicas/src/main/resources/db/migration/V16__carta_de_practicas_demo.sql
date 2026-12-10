-- CU-01 a CU-05: las prácticas de demostración que se cargaron antes del módulo de solicitudes ya tuvieron su
-- carta de presentación; se registra su solicitud aprobada para que el estudiante la vea y la descargue.
INSERT INTO solicitud (practica_id, ciclos_aprobados, creditos, fecha_solicitud, observacion, numero_carta, fecha_carta, alerta_enviada)
SELECT p.id, a.ciclos_aprobados, a.creditos,
       CAST(p.fecha_inicio - 21 AS TIMESTAMP) + TIME '09:30',
       NULL,
       LPAD(CAST(p.id AS VARCHAR), 3, '0') || '-' || EXTRACT(YEAR FROM p.fecha_inicio - 20) || '-EPIS-FIG-UNTELS',
       p.fecha_inicio - 20,
       FALSE
FROM practica p
JOIN estudiante_academico a ON a.usuario = p.estudiante_usuario
WHERE p.fecha_inicio IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM solicitud s WHERE s.practica_id = p.id);
