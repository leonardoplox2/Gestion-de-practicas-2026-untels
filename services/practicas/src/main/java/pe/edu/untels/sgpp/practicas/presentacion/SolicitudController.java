package pe.edu.untels.sgpp.practicas.presentacion;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarSolicitud;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarSolicitud.Requisitos;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarSolicitud.VistaSolicitud;

/** CU-01 a CU-07: solicitud y carta de presentación. */
@RestController
@RequestMapping("/api/practicas")
public class SolicitudController {

    private final GestionarSolicitud gestionar;

    public SolicitudController(GestionarSolicitud gestionar) {
        this.gestionar = gestionar;
    }

    public record DatosSolicitud(String entidadPropuesta) {
    }

    public record Motivo(String motivo) {
    }

    @GetMapping("/yo/requisitos")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public Requisitos requisitos(@AuthenticationPrincipal Jwt token) {
        return gestionar.requisitos(usuario(token));
    }

    @GetMapping("/yo/solicitud")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaSolicitud miSolicitud(@AuthenticationPrincipal Jwt token) {
        return gestionar.miSolicitud(usuario(token));
    }

    @PostMapping("/yo/solicitud")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaSolicitud solicitar(@AuthenticationPrincipal Jwt token, @RequestBody DatosSolicitud datos) {
        return gestionar.solicitar(usuario(token), datos.entidadPropuesta());
    }

    @PutMapping("/yo/solicitud")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaSolicitud subsanar(@AuthenticationPrincipal Jwt token, @RequestBody DatosSolicitud datos) {
        return gestionar.subsanar(usuario(token), datos.entidadPropuesta());
    }

    @GetMapping(value = "/yo/carta", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<byte[]> carta(@AuthenticationPrincipal Jwt token) {
        return pdf(gestionar.cartaPdf(usuario(token)), "carta-presentacion.pdf");
    }

    @GetMapping("/solicitudes")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<VistaSolicitud> bandeja() {
        return gestionar.bandeja();
    }

    @PostMapping("/solicitudes/{id}/aprobacion")
    @PreAuthorize("hasRole('DIRECTOR')")
    public VistaSolicitud aprobar(@PathVariable Long id) {
        return gestionar.aprobar(id);
    }

    @PostMapping("/solicitudes/{id}/observacion")
    @PreAuthorize("hasRole('DIRECTOR')")
    public VistaSolicitud observar(@PathVariable Long id, @RequestBody Motivo motivo) {
        return gestionar.observar(id, motivo.motivo());
    }

    static ResponseEntity<byte[]> pdf(byte[] contenido, String nombre) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombre + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }

    static String usuario(Jwt token) {
        return token.getClaimAsString("preferred_username");
    }
}
