package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.CasoNoContemplado;
import pe.edu.untels.sgpp.practicas.dominio.CasoRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Notificador;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;

/** CU-38: casos no contemplados en el reglamento; los resuelve el Director o el Coordinador académico. */
@Service
public class GestionarCasos {

    private final CasoRepositorio casos;
    private final PracticaRepositorio practicas;
    private final Notificador notificador;
    private final Clock reloj;

    public GestionarCasos(CasoRepositorio casos, PracticaRepositorio practicas, Notificador notificador, Clock reloj) {
        this.casos = casos;
        this.practicas = practicas;
        this.notificador = notificador;
        this.reloj = reloj;
    }

    public record VistaCaso(CasoNoContemplado caso, String estudiante) {
    }

    /** Prácticas a las que se puede vincular un caso, para elegirlas de una lista en vez de escribir el número. */
    public record OpcionPractica(Long id, String estudiante, String codigo, String estado) {
    }

    public List<OpcionPractica> practicas() {
        return practicas.listar().stream()
                .map(p -> new OpcionPractica(p.id(), p.estudianteNombre(), p.codigoEstudiante(), p.estado().name()))
                .sorted((a, b) -> a.estudiante().compareToIgnoreCase(b.estudiante()))
                .toList();
    }

    public List<VistaCaso> listar() {
        return casos.listar().stream().map(this::vista).toList();
    }

    @Transactional
    public VistaCaso registrar(Long practicaId, String descripcion, String usuario) {
        if (practicaId != null) {
            practicas.buscarPorId(practicaId).orElseThrow(() -> new PracticaNoEncontradaException(practicaId));
        }
        CasoNoContemplado caso = casos.guardar(CasoNoContemplado.registrar(practicaId, descripcion, usuario, LocalDate.now(reloj)));
        notificador.notificar("rol:COORDINADOR", "Nuevo caso no contemplado N.° " + caso.id() + " por resolver.");
        return vista(caso);
    }

    @Transactional
    public VistaCaso resolver(Long id, String resolucion, String usuario) {
        CasoNoContemplado caso = casos.buscar(id).orElseThrow(() -> new ReglaNegocioException("No existe el caso " + id));
        CasoNoContemplado resuelto = casos.guardar(caso.resolver(resolucion, usuario, LocalDate.now(reloj)));
        notificador.notificar(caso.registradoPor(), "El caso no contemplado N.° " + id + " fue resuelto.");
        if (caso.practicaId() != null) {
            practicas.buscarPorId(caso.practicaId()).ifPresent(p -> notificador.notificar(p.estudianteUsuario(),
                    "Se resolvió un caso sobre tu práctica: " + resuelto.resolucion()));
        }
        return vista(resuelto);
    }

    private VistaCaso vista(CasoNoContemplado c) {
        String estudiante = c.practicaId() == null ? null
                : practicas.buscarPorId(c.practicaId()).map(Practica::estudianteNombre).orElse(null);
        return new VistaCaso(c, estudiante);
    }
}
