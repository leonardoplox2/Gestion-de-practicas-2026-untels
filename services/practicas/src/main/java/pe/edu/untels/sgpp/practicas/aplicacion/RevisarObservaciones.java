package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.DecisionDocente;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.NoAutorizadoException;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ObservacionRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;

/** CU-42: el docente revisor confirma, modifica, agrega o elimina las observaciones del borrador. */
@Service
@Transactional
public class RevisarObservaciones {

    private final ExpedienteRepositorio expedientes;
    private final ObservacionRepositorio observaciones;

    public RevisarObservaciones(ExpedienteRepositorio expedientes, ObservacionRepositorio observaciones) {
        this.expedientes = expedientes;
        this.observaciones = observaciones;
    }

    public Observacion confirmar(Long expedienteId, Long observacionId, String docente) {
        return cambiar(expedienteId, observacionId, docente, Observacion::confirmar);
    }

    public Observacion modificar(Long expedienteId, Long observacionId, String docente,
            EstadoObservacion estado, String texto) {
        return cambiar(expedienteId, observacionId, docente, o -> o.modificar(estado, texto));
    }

    public Observacion eliminar(Long expedienteId, Long observacionId, String docente) {
        return cambiar(expedienteId, observacionId, docente, Observacion::eliminar);
    }

    public Observacion agregar(Long expedienteId, String docente, String seccion, EstadoObservacion estado, String texto) {
        enRevisionPor(expedienteId, docente);
        int siguiente = observaciones.listarPorExpediente(expedienteId).stream()
                .mapToInt(Observacion::numero).max().orElse(0) + 1;
        return observaciones.guardar(Observacion.agregada(expedienteId, siguiente, seccion, estado, texto));
    }

    /** Confirma de una vez todas las propuestas de la IA que el docente aún no tocó. */
    public List<Observacion> confirmarPendientes(Long expedienteId, String docente) {
        enRevisionPor(expedienteId, docente);
        observaciones.listarPorExpediente(expedienteId).stream()
                .filter(o -> o.decision() == DecisionDocente.PENDIENTE)
                .forEach(o -> observaciones.guardar(o.confirmar()));
        return observaciones.listarPorExpediente(expedienteId);
    }

    private Observacion cambiar(Long expedienteId, Long observacionId, String docente,
            UnaryOperator<Observacion> cambio) {
        enRevisionPor(expedienteId, docente);
        Observacion observacion = observaciones.buscarPorId(observacionId)
                .filter(o -> o.expedienteId().equals(expedienteId))
                .orElseThrow(() -> new ReglaNegocioException("La observación no pertenece al expediente " + expedienteId));
        return observaciones.guardar(cambio.apply(observacion));
    }

    private void enRevisionPor(Long expedienteId, String docente) {
        Expediente expediente = expedientes.buscarPorId(expedienteId)
                .orElseThrow(() -> new ExpedienteNoEncontradoException(expedienteId));
        if (!Objects.equals(expediente.docenteRevisor(), docente)) {
            throw new NoAutorizadoException("Solo el docente revisor asignado puede revisar el expediente " + expedienteId);
        }
        if (expediente.estado() != EstadoExpediente.EN_REVISION) {
            throw new ReglaNegocioException("El expediente " + expedienteId + " ya no está en revisión");
        }
    }
}
