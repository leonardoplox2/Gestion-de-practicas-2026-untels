package pe.edu.untels.sgpp.practicas.presentacion;

import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.pdf;
import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarDesarrollo;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarDesarrollo.Avance;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarDesarrollo.IncidenciaVista;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarDesarrollo.Seguimiento;
import pe.edu.untels.sgpp.practicas.dominio.Incidencia;
import pe.edu.untels.sgpp.practicas.dominio.Reunion;

/** CU-16 a CU-22: horas, monitoreo, reuniones, incidencias, sanciones y certificado. */
@RestController
@RequestMapping("/api/practicas")
public class DesarrolloController {

    private final GestionarDesarrollo gestionar;

    public DesarrolloController(GestionarDesarrollo gestionar) {
        this.gestionar = gestionar;
    }

    public record Horas(LocalDate fecha, int horas, String actividad) {
    }

    public record NuevoMonitoreo(LocalDate fecha, String modalidad, String observacion) {
    }

    public record NuevaReunion(LocalDateTime fechaHora, String lugar, String agenda) {
    }

    public record NuevaIncidencia(Incidencia.Tipo tipo, String descripcion) {
    }

    public record Resolucion(boolean sancionar, String resolucion) {
    }

    public record NuevoCertificado(String desempeno) {
    }

    @GetMapping("/yo/horas")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public Avance misHoras(@AuthenticationPrincipal Jwt token) {
        return gestionar.miAvance(usuario(token));
    }

    @PostMapping("/yo/horas")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public Avance registrarHoras(@AuthenticationPrincipal Jwt token, @RequestBody Horas h) {
        return gestionar.registrarHoras(usuario(token), h.fecha(), h.horas(), h.actividad());
    }

    @GetMapping(value = "/yo/certificado", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<byte[]> miCertificado(@AuthenticationPrincipal Jwt token) {
        return pdf(gestionar.miCertificadoPdf(usuario(token)), "certificado-practicas.pdf");
    }

    @GetMapping("/supervision")
    @PreAuthorize("hasRole('DOCENTE')")
    public List<Seguimiento> supervisados(@AuthenticationPrincipal Jwt token) {
        return gestionar.supervisados(usuario(token));
    }

    @GetMapping("/supervision/{id}")
    @PreAuthorize("hasRole('DOCENTE')")
    public Seguimiento supervisado(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return gestionar.detalleParaSupervisor(usuario(token), id);
    }

    @PostMapping("/supervision/{id}/monitoreos")
    @PreAuthorize("hasRole('DOCENTE')")
    public Seguimiento monitoreo(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody NuevoMonitoreo m) {
        return gestionar.registrarMonitoreo(usuario(token), id, m.fecha(), m.modalidad(), m.observacion());
    }

    @PostMapping("/supervision/{id}/incidencias")
    @PreAuthorize("hasRole('DOCENTE')")
    public Incidencia incidenciaSupervisor(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody NuevaIncidencia i) {
        return gestionar.reportarComoSupervisor(usuario(token), id, i.tipo(), i.descripcion());
    }

    @GetMapping("/reuniones")
    @PreAuthorize("hasAnyRole('DOCENTE', 'COMISION', 'PRESIDENTE_COMISION', 'DIRECTOR')")
    public List<Reunion> reuniones() {
        return gestionar.reuniones();
    }

    @PostMapping("/reuniones")
    @PreAuthorize("hasAnyRole('COMISION', 'PRESIDENTE_COMISION')")
    public Reunion convocar(@AuthenticationPrincipal Jwt token, @RequestBody NuevaReunion r) {
        return gestionar.convocar(usuario(token), r.fechaHora(), r.lugar(), r.agenda());
    }

    @GetMapping("/incidencias")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'COMISION', 'PRESIDENTE_COMISION')")
    public List<IncidenciaVista> incidencias() {
        return gestionar.incidencias();
    }

    @PostMapping("/incidencias/{id}/resolucion")
    @PreAuthorize("hasRole('DIRECTOR')")
    public IncidenciaVista resolver(@PathVariable Long id, @RequestBody Resolucion r) {
        return gestionar.resolver(id, r.sancionar(), r.resolucion());
    }

    @GetMapping("/entidad/practicantes/{id}")
    @PreAuthorize("hasRole('ENTIDAD')")
    public Seguimiento practicante(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return gestionar.detalleParaEntidad(usuario(token), id);
    }

    @PostMapping("/entidad/practicantes/{id}/incidencias")
    @PreAuthorize("hasRole('ENTIDAD')")
    public Incidencia incidenciaEntidad(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody NuevaIncidencia i) {
        return gestionar.reportarComoEntidad(usuario(token), id, i.tipo(), i.descripcion());
    }

    @PostMapping("/entidad/practicantes/{id}/certificado")
    @PreAuthorize("hasRole('ENTIDAD')")
    public Seguimiento certificado(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody NuevoCertificado c) {
        return gestionar.emitirCertificado(usuario(token), id, c.desempeno());
    }

    @GetMapping(value = "/entidad/practicantes/{id}/certificado", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ENTIDAD')")
    public ResponseEntity<byte[]> certificadoPdf(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        gestionar.detalleParaEntidad(usuario(token), id);
        return pdf(gestionar.certificadoPdf(id), "certificado-" + id + ".pdf");
    }
}
