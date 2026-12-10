package pe.edu.untels.sgpp.practicas.dominio;

/** Docente que puede revisar informes finales. El usuario es el de Keycloak. */
public record Docente(String usuario, String nombre) {
}
