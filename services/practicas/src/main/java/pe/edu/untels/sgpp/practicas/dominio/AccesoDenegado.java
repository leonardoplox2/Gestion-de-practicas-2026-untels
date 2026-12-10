package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDateTime;

/** Un intento de acceso que el sistema rechazó (403), para auditoría. */
public record AccesoDenegado(LocalDateTime fecha, String usuario, String roles, String metodo, String recurso, String motivo) {
}
