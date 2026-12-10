-- CU-42: decisión del docente sobre cada observación, conservando lo que propuso la IA.
ALTER TABLE observacion
    ADD COLUMN decision  VARCHAR(20),
    ADD COLUMN estado_ia VARCHAR(20),
    ADD COLUMN texto_ia  VARCHAR(2000);

UPDATE observacion SET decision = 'PENDIENTE', estado_ia = estado, texto_ia = texto;

ALTER TABLE observacion ALTER COLUMN decision SET NOT NULL;
