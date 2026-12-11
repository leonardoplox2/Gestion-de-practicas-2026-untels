package pe.edu.untels.sgpp.notificaciones.dominio;

import java.time.LocalDateTime;

/** CU-34: un aviso de la bandeja del usuario. */
public record Notificacion(long id, String mensaje, LocalDateTime fecha, boolean leida) {
}
