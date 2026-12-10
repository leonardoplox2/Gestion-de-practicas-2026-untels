package pe.edu.untels.sgpp.practicas.dominio;

/**
 * Avisos a usuarios (CU-34), que entrega el microservicio notificaciones. El destinatario es un usuario de
 * Keycloak, un rol con el prefijo "rol:" (por ejemplo "rol:DIRECTOR") o una entidad con el prefijo "ruc:".
 */
public interface Notificador {

    void notificar(String destinatario, String mensaje);
}
