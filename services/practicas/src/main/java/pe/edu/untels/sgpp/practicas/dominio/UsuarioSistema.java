package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

/** CU-36: cuenta de un usuario en el proveedor de identidad (Keycloak). */
public record UsuarioSistema(String id, String usuario, String nombre, String apellido, String correo,
        List<String> roles, boolean habilitado) {
}
