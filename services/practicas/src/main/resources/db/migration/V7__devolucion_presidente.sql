-- CU-43: motivo con el que el Presidente devuelve el memorándum al docente.
ALTER TABLE expediente ADD COLUMN comentario_devolucion VARCHAR(1000);
