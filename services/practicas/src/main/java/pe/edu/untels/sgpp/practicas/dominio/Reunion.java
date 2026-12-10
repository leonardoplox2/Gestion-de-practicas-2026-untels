package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDateTime;

/** CU-19: reunión de docentes supervisores convocada por la Comisión (Art. 12, 23). */
public record Reunion(Long id, LocalDateTime fechaHora, String lugar, String agenda, String convocadoPor) {

    public Reunion {
        if (fechaHora == null || lugar == null || lugar.isBlank() || agenda == null || agenda.isBlank()) {
            throw new ReglaNegocioException("Indica la fecha, el lugar y la agenda de la reunión");
        }
    }
}
