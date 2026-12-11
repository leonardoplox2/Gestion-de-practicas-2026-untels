package pe.edu.untels.sgpp.practicas.aplicacion;

import java.security.SecureRandom;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.DirectorioUsuarios;
import pe.edu.untels.sgpp.practicas.dominio.Docente;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.PlazaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.UsuarioSistema;

/**
 * CU-36: el Administrador crea cuentas, cambia su rol, las habilita o deshabilita y restablece la clave olvidada. La cuenta vive en Keycloak; el
 * docente y el representante de la entidad además se registran aquí para poder asignarlos y filtrar sus datos.
 */
@Service
public class GestionarUsuarios {

    public static final List<String> ROLES = List.of("ESTUDIANTE", "DIRECTOR", "COMISION", "PRESIDENTE_COMISION", "DOCENTE",
            "SECRETARIA", "ENTIDAD", "COORDINADOR", "ADMIN");
    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom AZAR = new SecureRandom();

    private final DirectorioUsuarios directorio;
    private final DocenteRepositorio docentes;
    private final PlazaRepositorio plazas;

    public GestionarUsuarios(DirectorioUsuarios directorio, DocenteRepositorio docentes, PlazaRepositorio plazas) {
        this.directorio = directorio;
        this.docentes = docentes;
        this.plazas = plazas;
    }

    public record NuevoUsuario(String usuario, String nombre, String apellido, String correo, String rol, String ruc) {
    }

    /** La clave temporal se muestra una sola vez al Administrador; Keycloak obliga a cambiarla al primer ingreso. */
    public record CuentaCreada(String usuario, String claveTemporal) {
    }

    public List<UsuarioSistema> listar() {
        return directorio.listar(ROLES);
    }

    @Transactional
    public CuentaCreada crear(NuevoUsuario n) {
        if (n.usuario() == null || !n.usuario().matches("[a-z0-9][a-z0-9._-]{2,39}")) {
            throw new ReglaNegocioException("El usuario debe tener de 3 a 40 caracteres: minúsculas, números, punto, guion");
        }
        if (n.nombre() == null || n.nombre().isBlank() || n.apellido() == null || n.apellido().isBlank()) {
            throw new ReglaNegocioException("Escribe el nombre y el apellido");
        }
        if (n.correo() != null && !n.correo().isBlank() && !n.correo().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ReglaNegocioException("El correo no es válido");
        }
        exigirRol(n.rol());
        if ("ENTIDAD".equals(n.rol()) && (n.ruc() == null || !n.ruc().matches("\\d{11}"))) {
            throw new ReglaNegocioException("Para una entidad receptora indica su RUC de 11 dígitos");
        }
        String clave = claveTemporal();
        directorio.crear(n.usuario(), n.nombre().strip(), n.apellido().strip(), n.correo(), n.rol(), clave);
        registrarDatosDelRol(n.usuario(), n.nombre().strip() + " " + n.apellido().strip(), n.rol(), n.ruc());
        return new CuentaCreada(n.usuario(), clave);
    }

    @Transactional
    public void cambiarRol(String usuario, String rol, String ruc, String administrador) {
        exigirRol(rol);
        if (usuario.equals(administrador)) {
            throw new ReglaNegocioException("No puedes cambiar tu propio rol");
        }
        if ("ENTIDAD".equals(rol) && (ruc == null || !ruc.matches("\\d{11}"))) {
            throw new ReglaNegocioException("Para una entidad receptora indica su RUC de 11 dígitos");
        }
        directorio.cambiarRol(usuario, rol, ROLES);
        UsuarioSistema u = listar().stream().filter(x -> x.usuario().equals(usuario)).findFirst().orElse(null);
        String nombre = u == null ? usuario : (u.nombre() + " " + u.apellido()).strip();
        registrarDatosDelRol(usuario, nombre, rol, ruc);
    }

    public void habilitar(String usuario, boolean habilitado, String administrador) {
        if (usuario.equals(administrador) && !habilitado) {
            throw new ReglaNegocioException("No puedes deshabilitar tu propia cuenta");
        }
        directorio.habilitar(usuario, habilitado);
    }

    /** El usuario olvidó su clave: se genera una temporal nueva que el Administrador entrega por un medio seguro. */
    public CuentaCreada restablecerClave(String usuario, String administrador) {
        if (usuario.equals(administrador)) {
            throw new ReglaNegocioException("Tu propia clave se cambia desde tu cuenta de Keycloak, no desde aquí");
        }
        String clave = claveTemporal();
        directorio.restablecerClave(usuario, clave);
        return new CuentaCreada(usuario, clave);
    }

    private void registrarDatosDelRol(String usuario, String nombre, String rol, String ruc) {
        if ("DOCENTE".equals(rol) && !docentes.existe(usuario)) {
            docentes.guardar(new Docente(usuario, nombre));
        }
        if ("ENTIDAD".equals(rol)) {
            plazas.vincularEntidad(usuario, ruc);
        }
    }

    private static void exigirRol(String rol) {
        if (!ROLES.contains(rol)) {
            throw new ReglaNegocioException("Rol no válido: " + rol);
        }
    }

    private static String claveTemporal() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            s.append(LETRAS.charAt(AZAR.nextInt(LETRAS.length())));
        }
        return s.toString();
    }
}
