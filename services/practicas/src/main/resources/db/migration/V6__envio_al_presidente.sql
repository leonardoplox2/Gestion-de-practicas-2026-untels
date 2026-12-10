-- CU-13: el docente envía el memorándum al Presidente; se guarda el resultado y la fecha del envío.
ALTER TABLE expediente ADD COLUMN resultado VARCHAR(20);
ALTER TABLE expediente ADD COLUMN fecha_envio DATE;
