package pe.edu.untels.sgpp.notificaciones.dominio;

import java.util.List;

/**
 * CU-34: aviso que otro servicio pide entregar. Cada destinatario es un usuario o "rol:NOMBRE"; el mensaje se
 * recorta a 500 caracteres para que un texto largo no haga perder el aviso.
 */
public record Aviso(List<String> destinatarios, String mensaje) {

    public static final int LARGO_MENSAJE = 500;
    public static final int LARGO_DESTINATARIO = 100;

    public Aviso {
        if (destinatarios == null || destinatarios.isEmpty()) {
            throw new IllegalArgumentException("El aviso necesita al menos un destinatario");
        }
        destinatarios = destinatarios.stream().map(d -> d == null ? "" : d.strip()).distinct().toList();
        if (destinatarios.stream().anyMatch(d -> d.isEmpty() || d.length() > LARGO_DESTINATARIO)) {
            throw new IllegalArgumentException("Destinatario vacío o de más de " + LARGO_DESTINATARIO + " caracteres");
        }
        if (mensaje == null || mensaje.isBlank()) {
            throw new IllegalArgumentException("El aviso necesita un mensaje");
        }
        mensaje = mensaje.strip();
        if (mensaje.length() > LARGO_MENSAJE) {
            mensaje = mensaje.substring(0, LARGO_MENSAJE);
        }
    }
}
