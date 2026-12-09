-- Reevaluación: el informe corregido es un expediente nuevo que apunta al observado (historial).
ALTER TABLE expediente ADD COLUMN expediente_anterior_id BIGINT REFERENCES expediente (id);
