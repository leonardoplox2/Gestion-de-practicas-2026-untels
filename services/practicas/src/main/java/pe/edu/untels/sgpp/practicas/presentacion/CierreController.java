package pe.edu.untels.sgpp.practicas.presentacion;

import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.pdf;
import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.usuario;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarCierre;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarCierre.VistaAmpliacion;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarCierre.VistaCierre;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarDesarrollo;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.NoAutorizadoException;

/** CU-24, CU-25 y CU-28 a CU-30. */
@RestController
@RequestMapping("/api/practicas")
public class CierreController {

    private final GestionarCierre gestionar;
    private final GestionarDesarrollo desarrollo;
    private final ExpedienteRepositorio expedientes;

    public CierreController(GestionarCierre gestionar, GestionarDesarrollo desarrollo, ExpedienteRepositorio expedientes) {
        this.gestionar = gestionar;
        this.desarrollo = desarrollo;
        this.expedientes = expedientes;
    }

    public record Motivo(String motivo) {
    }

    public record Resolucion(boolean aprobar, String resolucion) {
    }

    @GetMapping("/yo/cierre")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaCierre miCierre(@AuthenticationPrincipal Jwt token) {
        return gestionar.miCierre(usuario(token));
    }

    @PostMapping("/yo/ampliacion")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaCierre solicitarAmpliacion(@AuthenticationPrincipal Jwt token, @RequestBody Motivo m) {
        return gestionar.solicitarAmpliacion(usuario(token), m.motivo());
    }

    @GetMapping(value = "/yo/constancia", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<byte[]> miConstancia(@AuthenticationPrincipal Jwt token) {
        return pdf(gestionar.miConstanciaPdf(usuario(token)), "constancia-practicas.pdf");
    }

    @GetMapping("/ampliaciones")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<VistaAmpliacion> ampliaciones() {
        return gestionar.ampliaciones();
    }

    @PostMapping("/ampliaciones/{practicaId}/resolucion")
    @PreAuthorize("hasRole('DIRECTOR')")
    public VistaAmpliacion resolver(@PathVariable Long practicaId, @RequestBody Resolucion r) {
        return gestionar.resolverAmpliacion(practicaId, r.aprobar(), r.resolucion());
    }

    @GetMapping("/cierres")
    @PreAuthorize("hasAnyRole('PRESIDENTE_COMISION', 'DIRECTOR')")
    public List<VistaCierre> porCerrar() {
        return gestionar.porCerrar();
    }

    @PostMapping("/cierres/{practicaId}/dictamen")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public VistaCierre dictamen(@PathVariable Long practicaId) {
        return gestionar.emitirDictamen(practicaId);
    }

    @GetMapping(value = "/cierres/{practicaId}/dictamen", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('PRESIDENTE_COMISION', 'DIRECTOR')")
    public ResponseEntity<byte[]> dictamenPdf(@PathVariable Long practicaId) {
        return pdf(gestionar.dictamenPdf(practicaId), "dictamen-" + practicaId + ".pdf");
    }

    @PostMapping("/cierres/{practicaId}/constancia")
    @PreAuthorize("hasRole('DIRECTOR')")
    public VistaCierre constancia(@PathVariable Long practicaId) {
        return gestionar.emitirConstancia(practicaId);
    }

    @GetMapping(value = "/cierres/{practicaId}/constancia", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('PRESIDENTE_COMISION', 'DIRECTOR')")
    public ResponseEntity<byte[]> constanciaPdf(@PathVariable Long practicaId) {
        return pdf(gestionar.constanciaPdf(practicaId), "constancia-" + practicaId + ".pdf");
    }

    /** CU-24: el revisor y el Presidente ven el certificado F-05 anexado al expediente. */
    @GetMapping(value = "/expedientes/{id}/certificado", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('DOCENTE', 'PRESIDENTE_COMISION')")
    public ResponseEntity<byte[]> certificadoDelExpediente(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        var expediente = expedientes.buscarPorId(id).orElseThrow(() -> new ExpedienteNoEncontradoException(id));
        boolean esPresidente = token.getClaimAsMap("realm_access") != null
                && String.valueOf(token.getClaimAsMap("realm_access").get("roles")).contains("PRESIDENTE_COMISION");
        if (!esPresidente && !usuario(token).equals(expediente.docenteRevisor())) {
            throw new NoAutorizadoException("No eres el docente revisor de este expediente");
        }
        return pdf(desarrollo.certificadoPdf(expediente.practicaId()), "certificado-expediente-" + id + ".pdf");
    }
}
