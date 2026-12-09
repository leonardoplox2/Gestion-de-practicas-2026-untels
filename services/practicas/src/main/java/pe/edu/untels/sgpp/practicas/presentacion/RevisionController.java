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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.practicas.aplicacion.ConsultarRevision;
import pe.edu.untels.sgpp.practicas.aplicacion.ElaborarMemorandum;
import pe.edu.untels.sgpp.practicas.aplicacion.RevisarObservaciones;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** El docente revisor consulta sus expedientes y el borrador de la IA (CU-41, CU-42). */
@RestController
@RequestMapping("/api/practicas")
@PreAuthorize("hasAnyRole('DOCENTE', 'PRESIDENTE_COMISION')")
public class RevisionController {

    private final ConsultarRevision consultarRevision;
    private final RevisarObservaciones revisar;
    private final ElaborarMemorandum memorandum;

    public RevisionController(ConsultarRevision consultarRevision, RevisarObservaciones revisar,
            ElaborarMemorandum memorandum) {
        this.consultarRevision = consultarRevision;
        this.revisar = revisar;
        this.memorandum = memorandum;
    }

    public record ObservacionRequest(String seccion, EstadoObservacion estado, String texto) {
    }

    // CU-42: decisiones del docente revisor sobre el borrador.

    @PostMapping("/expedientes/{id}/observaciones/{obs}/confirmacion")
    @PreAuthorize("hasRole('DOCENTE')")
    public Observacion confirmar(@PathVariable Long id, @PathVariable Long obs, JwtAuthenticationToken token) {
        return revisar.confirmar(id, obs, usuario(token));
    }

    @PostMapping("/expedientes/{id}/observaciones/confirmacion")
    @PreAuthorize("hasRole('DOCENTE')")
    public List<Observacion> confirmarPendientes(@PathVariable Long id, JwtAuthenticationToken token) {
        return revisar.confirmarPendientes(id, usuario(token));
    }

    @PutMapping("/expedientes/{id}/observaciones/{obs}")
    @PreAuthorize("hasRole('DOCENTE')")
    public Observacion modificar(@PathVariable Long id, @PathVariable Long obs, @RequestBody ObservacionRequest cambio,
            JwtAuthenticationToken token) {
        return revisar.modificar(id, obs, usuario(token), cambio.estado(), cambio.texto());
    }

    @DeleteMapping("/expedientes/{id}/observaciones/{obs}")
    @PreAuthorize("hasRole('DOCENTE')")
    public Observacion eliminar(@PathVariable Long id, @PathVariable Long obs, JwtAuthenticationToken token) {
        return revisar.eliminar(id, obs, usuario(token));
    }

    @PostMapping("/expedientes/{id}/observaciones")
    @PreAuthorize("hasRole('DOCENTE')")
    public Observacion agregar(@PathVariable Long id, @RequestBody ObservacionRequest nueva, JwtAuthenticationToken token) {
        return revisar.agregar(id, usuario(token), nueva.seccion(), nueva.estado(), nueva.texto());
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

    // CU-13: vista previa del memorándum y envío al Presidente.

    @GetMapping("/expedientes/{id}/memorandum")
    @PreAuthorize("hasAnyRole('DOCENTE', 'PRESIDENTE_COMISION', 'SECRETARIA')")
    public ResponseEntity<byte[]> memorandum(@PathVariable Long id, JwtAuthenticationToken token) {
        autorizado(id, token);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename("memorandum-expediente-" + id + ".pdf").build().toString())
                .body(memorandum.pdf(id));
    }

    @PostMapping("/expedientes/{id}/envio")
    @PreAuthorize("hasRole('DOCENTE')")
    public ResumenExpediente enviar(@PathVariable Long id, JwtAuthenticationToken token) {
        return memorandum.enviar(id, usuario(token));
    }

    /** Un docente solo ve los expedientes que se le asignaron; el Presidente ve todos. */
    private ResumenExpediente autorizado(Long id, JwtAuthenticationToken token) {
        ResumenExpediente expediente = consultarRevision.expediente(id);
        // Secretaría solo llega aquí desde el memorándum (el resto del controlador no la admite).
        boolean veTodo = token.getAuthorities().stream().anyMatch(a -> "ROLE_PRESIDENTE_COMISION".equals(a.getAuthority())
                || "ROLE_SECRETARIA".equals(a.getAuthority()));
        if (!veTodo && !Objects.equals(expediente.docenteRevisor(), usuario(token))) {
            throw new AccessDeniedException("El expediente " + id + " no está asignado a este docente");
        }
        return expediente;
    }

    private static String usuario(JwtAuthenticationToken token) {
        return token.getToken().getClaimAsString("preferred_username");
    }
}
