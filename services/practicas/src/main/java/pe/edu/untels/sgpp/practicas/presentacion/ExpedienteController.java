package pe.edu.untels.sgpp.practicas.presentacion;

import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.untels.sgpp.practicas.aplicacion.AprobarMemorandum;
import pe.edu.untels.sgpp.practicas.aplicacion.AsignarRevisor;
import pe.edu.untels.sgpp.practicas.aplicacion.ConsultarExpedientes;
import pe.edu.untels.sgpp.practicas.aplicacion.PresentarInforme;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Docente;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

@RestController
@RequestMapping("/api/practicas")
public class ExpedienteController {

    private final PresentarInforme presentarInforme;
    private final ConsultarExpedientes consultarExpedientes;
    private final AsignarRevisor asignarRevisor;
    private final AprobarMemorandum aprobarMemorandum;
    private final DocenteRepositorio docentes;

    public ExpedienteController(PresentarInforme presentarInforme, ConsultarExpedientes consultarExpedientes,
            AsignarRevisor asignarRevisor, AprobarMemorandum aprobarMemorandum, DocenteRepositorio docentes) {
        this.presentarInforme = presentarInforme;
        this.consultarExpedientes = consultarExpedientes;
        this.asignarRevisor = asignarRevisor;
        this.aprobarMemorandum = aprobarMemorandum;
        this.docentes = docentes;
    }

    /** CU-23 + CU-39: presentar informe final (F-06) y declaración jurada, ambos en PDF. */
    @PostMapping("/yo/expediente")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    @ResponseStatus(HttpStatus.CREATED)
    public Expediente presentar(@AuthenticationPrincipal Jwt token,
            @RequestPart("informe") MultipartFile informe,
            @RequestPart("declaracionJurada") MultipartFile declaracionJurada) {
        return presentarInforme.ejecutar(usuario(token), pdf(informe), pdf(declaracionJurada));
    }

    /** CU-33: el estudiante consulta el estado de su expediente. */
    @GetMapping("/yo/expediente")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<Expediente> miExpediente(@AuthenticationPrincipal Jwt token) {
        return ResponseEntity.of(consultarExpedientes.delEstudiante(usuario(token)));
    }

    /** Bandeja del Presidente de la Comisión (CU-39, CU-40). */
    @GetMapping("/expedientes")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public List<ResumenExpediente> porEstado(@RequestParam EstadoExpediente estado) {
        return consultarExpedientes.porEstado(estado);
    }

    /** Docentes que el Presidente puede asignar como revisores. */
    @GetMapping("/docentes")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public List<Docente> docentes() {
        return docentes.listar();
    }

    public record AsignacionRequest(String docenteUsuario) {
    }

    /** CU-40: asignar docente revisor; el expediente pasa a EN_REVISION. */
    @PostMapping("/expedientes/{id}/asignacion")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public Expediente asignar(@PathVariable Long id, @RequestBody AsignacionRequest solicitud) {
        return asignarRevisor.ejecutar(id, solicitud.docenteUsuario());
    }

    public record DevolucionRequest(String comentario) {
    }

    /** CU-43: aprobar el memorándum; pasa a Secretaría para la entrega. */
    @PostMapping("/expedientes/{id}/aprobacion")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public ResumenExpediente aprobar(@PathVariable Long id) {
        return aprobarMemorandum.aprobar(id);
    }

    /** CU-43: devolver el memorándum al docente con el motivo. */
    @PostMapping("/expedientes/{id}/devolucion")
    @PreAuthorize("hasRole('PRESIDENTE_COMISION')")
    public ResumenExpediente devolver(@PathVariable Long id, @RequestBody DevolucionRequest solicitud) {
        return aprobarMemorandum.devolver(id, solicitud.comentario());
    }

    private static String usuario(Jwt token) {
        return token.getClaimAsString("preferred_username");
    }

    private static ArchivoPdf pdf(MultipartFile archivo) {
        try {
            return new ArchivoPdf(archivo.getOriginalFilename(), archivo.getBytes());
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo leer el archivo " + archivo.getOriginalFilename());
        }
    }
}
