package pe.edu.untels.sgpp.practicas.presentacion;

import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.pdf;
import static pe.edu.untels.sgpp.practicas.presentacion.SolicitudController.usuario;

import java.time.LocalDate;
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
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarFormalizacion;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarFormalizacion.DatosPlaza;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarFormalizacion.VistaPlaza;
import pe.edu.untels.sgpp.practicas.dominio.Plaza.TipoFormalizacion;

/** CU-08 a CU-12, CU-14 y CU-15. */
@RestController
@RequestMapping("/api/practicas")
public class FormalizacionController {

    private static final String COMISION = "hasAnyRole('COMISION', 'PRESIDENTE_COMISION')";

    private final GestionarFormalizacion gestionar;

    public FormalizacionController(GestionarFormalizacion gestionar) {
        this.gestionar = gestionar;
    }

    public record Verificacion(boolean apta, String motivo) {
    }

    public record Documento(TipoFormalizacion tipo, String numero, LocalDate fecha) {
    }

    public record Supervisor(String docenteUsuario) {
    }

    @GetMapping("/yo/plaza")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaPlaza miPlaza(@AuthenticationPrincipal Jwt token) {
        return gestionar.miPlaza(usuario(token));
    }

    @PostMapping("/yo/plaza")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaPlaza registrarPlaza(@AuthenticationPrincipal Jwt token, @RequestBody DatosPlaza datos) {
        return gestionar.registrarPlaza(usuario(token), datos);
    }

    @PostMapping("/yo/plaza/compromiso")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public VistaPlaza firmarCompromiso(@AuthenticationPrincipal Jwt token) {
        return gestionar.firmarCompromiso(usuario(token));
    }

    @GetMapping(value = "/yo/plaza/compromiso", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<byte[]> compromiso(@AuthenticationPrincipal Jwt token) {
        return pdf(gestionar.compromisoPdf(usuario(token)), "carta-compromiso.pdf");
    }

    @GetMapping("/formalizacion")
    @PreAuthorize("hasAnyRole('COMISION', 'PRESIDENTE_COMISION', 'DIRECTOR')")
    public List<VistaPlaza> bandeja() {
        return gestionar.bandeja();
    }

    @PostMapping("/formalizacion/{id}/verificacion")
    @PreAuthorize(COMISION)
    public VistaPlaza verificar(@PathVariable Long id, @RequestBody Verificacion v) {
        return gestionar.verificarEntidad(id, v.apta(), v.motivo());
    }

    @PostMapping("/formalizacion/{id}/documento")
    @PreAuthorize(COMISION)
    public VistaPlaza formalizar(@PathVariable Long id, @RequestBody Documento d) {
        return gestionar.formalizar(id, d.tipo(), d.numero(), d.fecha());
    }

    @PostMapping("/formalizacion/{id}/ficha")
    @PreAuthorize(COMISION)
    public VistaPlaza ficha(@PathVariable Long id) {
        return gestionar.registrarFicha(id);
    }

    @GetMapping(value = "/formalizacion/{id}/ficha", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('COMISION', 'PRESIDENTE_COMISION', 'DIRECTOR')")
    public ResponseEntity<byte[]> fichaPdf(@PathVariable Long id) {
        return pdf(gestionar.fichaPdf(id), "ficha-practica-" + id + ".pdf");
    }

    @PostMapping("/formalizacion/{id}/supervisor")
    @PreAuthorize("hasAnyRole('COMISION', 'PRESIDENTE_COMISION', 'DIRECTOR')")
    public VistaPlaza supervisor(@PathVariable Long id, @RequestBody Supervisor s) {
        return gestionar.asignarSupervisor(id, s.docenteUsuario());
    }

    @GetMapping("/entidad/practicantes")
    @PreAuthorize("hasRole('ENTIDAD')")
    public List<VistaPlaza> practicantes(@AuthenticationPrincipal Jwt token) {
        return gestionar.practicantesDeEntidad(usuario(token));
    }

    @PostMapping("/entidad/practicantes/{id}/aceptacion")
    @PreAuthorize("hasRole('ENTIDAD')")
    public VistaPlaza aceptar(@AuthenticationPrincipal Jwt token, @PathVariable Long id, @RequestBody Documento d) {
        return gestionar.aceptarPorEntidad(usuario(token), id, d.numero(), d.fecha());
    }
}
