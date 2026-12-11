package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

/** CU-36: cuentas y roles del sistema; el adaptador habla con la API de administración de Keycloak. */
public interface DirectorioUsuarios {

    List<UsuarioSistema> listar(List<String> roles);

    void crear(String usuario, String nombre, String apellido, String correo, String rol, String claveTemporal);

    void cambiarRol(String usuario, String rolNuevo, List<String> rolesDelSistema);

    void habilitar(String usuario, boolean habilitado);

    /** Clave temporal nueva: Keycloak obliga a cambiarla en el siguiente ingreso. */
    void restablecerClave(String usuario, String claveTemporal);
}
