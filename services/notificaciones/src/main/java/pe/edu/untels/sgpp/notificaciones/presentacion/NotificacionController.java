package pe.edu.untels.sgpp.notificaciones.presentacion;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.notificaciones.aplicacion.GestionarNotificaciones;
import pe.edu.untels.sgpp.notificaciones.aplicacion.GestionarNotificaciones.Bandeja;
import pe.edu.untels.sgpp.notificaciones.dominio.Aviso;

/** CU-34: bandeja de notificaciones. Los usuarios la leen por el gateway; practicas envía los avisos. */
@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final GestionarNotificaciones notificaciones;

    public NotificacionController(GestionarNotificaciones notificaciones) {
        this.notificaciones = notificaciones;
    }

    public record NuevoAviso(List<String> destinatarios, String mensaje) {
    }

    @GetMapping
    public Bandeja mias(@AuthenticationPrincipal Jwt token) {
        return notificaciones.mias(usuario(token), roles(token));
    }

    @PostMapping("/lectura")
    public Bandeja marcarLeidas(@AuthenticationPrincipal Jwt token) {
        return notificaciones.marcarLeidas(usuario(token), roles(token));
    }

    @PostMapping
    @PreAuthorize("hasRole('SERVICIO')")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void enviar(@RequestBody NuevoAviso aviso) {
        notificaciones.enviar(new Aviso(aviso.destinatarios(), aviso.mensaje()));
    }

    private static String usuario(Jwt token) {
        return token.getClaimAsString("preferred_username");
    }

    private static List<String> roles(Jwt token) {
        Map<String, Object> acceso = token.getClaimAsMap("realm_access");
        if (acceso == null || !(acceso.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream().map(String::valueOf).toList();
    }
}
