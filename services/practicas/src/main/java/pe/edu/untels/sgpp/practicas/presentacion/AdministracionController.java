package pe.edu.untels.sgpp.practicas.presentacion;

import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.usuario;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarBanco;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarUsuarios;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarUsuarios.CuentaCreada;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarUsuarios.NuevoUsuario;
import pe.edu.untels.sgpp.practicas.aplicacion.Reglamento;
import pe.edu.untels.sgpp.practicas.dominio.AccesoDenegado;
import pe.edu.untels.sgpp.practicas.dominio.Auditoria;
import pe.edu.untels.sgpp.practicas.dominio.CriterioBanco;
import pe.edu.untels.sgpp.practicas.dominio.Parametro;
import pe.edu.untels.sgpp.practicas.dominio.UsuarioSistema;

/** CU-36 y CU-37 (Administrador) y CU-44 (Presidente de la Comisión). */
@RestController
@RequestMapping("/api/practicas")
public class AdministracionController {

    private final GestionarUsuarios usuarios;
    private final Reglamento reglamento;
    private final GestionarBanco banco;
    private final Auditoria auditoria;

    public AdministracionController(GestionarUsuarios usuarios, Reglamento reglamento, GestionarBanco banco, Auditoria auditoria) {
        this.usuarios = usuarios;
        this.reglamento = reglamento;
        this.banco = banco;
        this.auditoria = auditoria;
    }

    /** Escenario de seguridad: los últimos accesos denegados. */
    @GetMapping("/admin/auditoria")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AccesoDenegado> auditoria() {
        return auditoria.recientes(100);
    }

    public record CambioRol(String rol, String ruc) {
    }

    public record Habilitacion(boolean habilitado) {
    }

    public record Valor(int valor) {
    }

    @GetMapping("/admin/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioSistema> usuarios() {
        return usuarios.listar();
    }

    @PostMapping("/admin/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public CuentaCreada crear(@RequestBody NuevoUsuario n) {
        return usuarios.crear(n);
    }

    @PutMapping("/admin/usuarios/{usuario}/rol")
    @PreAuthorize("hasRole('ADMIN')")
    public void cambiarRol(@AuthenticationPrincipal Jwt token, @PathVariable String usuario, @RequestBody CambioRol c) {
        usuarios.cambiarRol(usuario, c.rol(), c.ruc(), usuario(token));
    }

    @PutMapping("/admin/usuarios/{usuario}/habilitado")
    @PreAuthorize("hasRole('ADMIN')")
    public void habilitar(@AuthenticationPrincipal Jwt token, @PathVariable String usuario, @RequestBody Habilitacion h) {
        usuarios.habilitar(usuario, h.habilitado(), usuario(token));
    }

    @PostMapping("/admin/usuarios/{usuario}/clave")
    @PreAuthorize("hasRole('ADMIN')")
    public CuentaCreada restablecerClave(@AuthenticationPrincipal Jwt token, @PathVariable String usuario) {
        return usuarios.restablecerClave(usuario, usuario(token));
    }

    @GetMapping("/admin/parametros")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Parametro> parametros() {
        return reglamento.listar();
    }

    @PutMapping("/admin/parametros/{clave}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Parametro> actualizar(@PathVariable String clave, @RequestBody Valor v) {
        reglamento.actualizar(clave, v.valor());
        return reglamento.listar();
    }

    @GetMapping("/banco")
    @PreAuthorize("hasAnyRole('PRESIDENTE_COMISION', 'ADMIN')")
    public List<CriterioBanco> banco() {
        return banco.listar();
    }

    @PostMapping("/banco")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public CriterioBanco agregar(@RequestBody CriterioBanco c) {
        return banco.agregar(c);
    }

    @PutMapping("/banco/{codigo}")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public CriterioBanco editar(@PathVariable String codigo, @RequestBody CriterioBanco c) {
        return banco.editar(codigo, c);
    }
}
