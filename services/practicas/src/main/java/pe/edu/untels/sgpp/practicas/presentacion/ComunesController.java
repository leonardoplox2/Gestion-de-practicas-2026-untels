package pe.edu.untels.sgpp.practicas.presentacion;

import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.usuario;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.practicas.aplicacion.GenerarReporte;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarCasos;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarCasos.VistaCaso;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarNotificaciones;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarNotificaciones.Bandeja;
import pe.edu.untels.sgpp.practicas.dominio.Reporte;

/** CU-34, CU-35 y CU-38: servicios comunes a todos los módulos. */
@RestController
@RequestMapping("/api/practicas")
public class ComunesController {

    private final GestionarNotificaciones notificaciones;
    private final GenerarReporte reportes;
    private final GestionarCasos casos;

    public ComunesController(GestionarNotificaciones notificaciones, GenerarReporte reportes, GestionarCasos casos) {
        this.notificaciones = notificaciones;
        this.reportes = reportes;
        this.casos = casos;
    }

    public record NuevoCaso(Long practicaId, String descripcion) {
    }

    public record Resolucion(String resolucion) {
    }

    @GetMapping("/notificaciones")
    public Bandeja notificaciones(@AuthenticationPrincipal Jwt token) {
        return notificaciones.mias(usuario(token), roles(token));
    }

    @PostMapping("/notificaciones/lectura")
    public Bandeja marcarLeidas(@AuthenticationPrincipal Jwt token) {
        return notificaciones.marcarLeidas(usuario(token), roles(token));
    }

    @GetMapping("/reportes")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'COMISION', 'PRESIDENTE_COMISION', 'COORDINADOR')")
    public Reporte reporte(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reportes.del(desde, hasta);
    }

    @GetMapping("/casos")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'COORDINADOR')")
    public List<VistaCaso> casos() {
        return casos.listar();
    }

    @PostMapping("/casos")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'COORDINADOR')")
    public VistaCaso registrarCaso(@AuthenticationPrincipal Jwt token, @RequestBody NuevoCaso c) {
        return casos.registrar(c.practicaId(), c.descripcion(), usuario(token));
    }

    @PostMapping("/casos/{id}/resolucion")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'COORDINADOR')")
    public VistaCaso resolverCaso(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody Resolucion r) {
        return casos.resolver(id, r.resolucion(), usuario(token));
    }

    static List<String> roles(Jwt token) {
        Map<String, Object> acceso = token.getClaimAsMap("realm_access");
        if (acceso == null || !(acceso.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream().map(String::valueOf).toList();
    }
}
