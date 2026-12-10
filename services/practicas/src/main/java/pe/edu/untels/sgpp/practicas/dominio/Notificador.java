package pe.edu.untels.sgpp.practicas.dominio;

/**
 * Avisos a usuarios (CU-34). El destinatario es un usuario de Keycloak o un rol con el prefijo "rol:",
 * por ejemplo "rol:DIRECTOR".
 */
public interface Notificador {

    void notificar(String destinatario, String mensaje);
}
