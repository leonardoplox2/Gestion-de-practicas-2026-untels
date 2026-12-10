package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** CU-18: visita o seguimiento del docente supervisor (Art. 11, 23). */
public record Monitoreo(Long id, Long practicaId, LocalDate fecha, String modalidad, String observacion, String docente) {

    public Monitoreo {
        if (fecha == null || modalidad == null || modalidad.isBlank() || observacion == null || observacion.isBlank()) {
            throw new ReglaNegocioException("Indica la fecha, la modalidad y lo observado en el monitoreo");
        }
    }
}
