package pe.edu.untels.sgpp.practicas.presentacion;

import java.util.List;
import java.util.Objects;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.practicas.aplicacion.ConsultarRevision;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** El docente revisor consulta sus expedientes y el borrador de la IA (CU-41, CU-42). */
@RestController
@RequestMapping("/api/practicas")
@PreAuthorize("hasAnyRole('DOCENTE', 'PRESIDENTE_COMISION')")
public class RevisionController {

    private final ConsultarRevision consultarRevision;

    public RevisionController(ConsultarRevision consultarRevision) {
        this.consultarRevision = consultarRevision;
    }

    @GetMapping("/docente/expedientes")
    @PreAuthorize("hasRole('DOCENTE')")
    public List<ResumenExpediente> bandeja(JwtAuthenticationToken token) {
        return consultarRevision.bandejaDelDocente(usuario(token));
    }

    @GetMapping("/expedientes/{id}")
    public ResumenExpediente expediente(@PathVariable Long id, JwtAuthenticationToken token) {
        return autorizado(id, token);
    }

    @GetMapping("/expedientes/{id}/observaciones")
    public List<Observacion> borrador(@PathVariable Long id, JwtAuthenticationToken token) {
        autorizado(id, token);
        return consultarRevision.borrador(id);
    }

    @GetMapping("/expedientes/{id}/informe")
    public ResponseEntity<byte[]> informe(@PathVariable Long id, JwtAuthenticationToken token) {
        autorizado(id, token);
        ArchivoPdf pdf = consultarRevision.informe(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(pdf.nombre()).build().toString())
                .body(pdf.contenido());
    }

    /** Un docente solo ve los expedientes que se le asignaron; el Presidente ve todos. */
    private ResumenExpediente autorizado(Long id, JwtAuthenticationToken token) {
        ResumenExpediente expediente = consultarRevision.expediente(id);
        boolean esPresidente = token.getAuthorities().stream()
                .anyMatch(a -> "ROLE_PRESIDENTE_COMISION".equals(a.getAuthority()));
        if (!esPresidente && !Objects.equals(expediente.docenteRevisor(), usuario(token))) {
            throw new AccessDeniedException("El expediente " + id + " no está asignado a este docente");
        }
        return expediente;
    }

    private static String usuario(JwtAuthenticationToken token) {
        return token.getToken().getClaimAsString("preferred_username");
    }
}
