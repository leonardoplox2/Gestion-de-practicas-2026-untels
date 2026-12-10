package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDateTime;

/** CU-34: un aviso de la bandeja del usuario. */
public record Notificacion(long id, String mensaje, LocalDateTime fecha, boolean leida) {
}
