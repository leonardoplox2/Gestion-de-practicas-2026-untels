package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** Fila de las bandejas: el expediente con los datos del estudiante y la entidad. */
public record ResumenExpediente(
        Long id,
        String estudianteNombre,
        String codigoEstudiante,
        String entidad,
        LocalDate fechaPresentacion,
        boolean fueraDePlazo,
        EstadoExpediente estado,
        String docenteRevisor,
        String docenteNombre,
        EstadoObservacion resultado,
        String comentarioDevolucion,
        Long expedienteAnteriorId) {
}
