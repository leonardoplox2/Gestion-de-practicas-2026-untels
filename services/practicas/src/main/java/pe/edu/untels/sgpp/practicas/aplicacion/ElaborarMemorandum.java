package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.Docente;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorMemorandum;
import pe.edu.untels.sgpp.practicas.dominio.Memorandum;
import pe.edu.untels.sgpp.practicas.dominio.NoAutorizadoException;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ObservacionRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** CU-13: vista previa del memorándum y envío al Presidente de la Comisión. */
@Service
@Transactional
public class ElaborarMemorandum {

    private final ExpedienteRepositorio expedientes;
    private final ObservacionRepositorio observaciones;
    private final DocenteRepositorio docentes;
    private final GeneradorMemorandum generador;
    private final DatosComision comision;
    private final Clock reloj;

    public ElaborarMemorandum(ExpedienteRepositorio expedientes, ObservacionRepositorio observaciones,
            DocenteRepositorio docentes, GeneradorMemorandum generador, DatosComision comision, Clock reloj) {
        this.expedientes = expedientes;
        this.observaciones = observaciones;
        this.docentes = docentes;
        this.generador = generador;
        this.comision = comision;
        this.reloj = reloj;
    }

    /** Mientras el docente revisa sale como borrador con la fecha de hoy; después, tal como se envió. */
    @Transactional(readOnly = true)
    public byte[] pdf(Long expedienteId) {
        Expediente expediente = buscar(expedienteId);
        List<Observacion> lista = observaciones.listarPorExpediente(expedienteId);
        boolean borrador = expediente.estado() == EstadoExpediente.EN_REVISION;
        return generador.pdf(memorandum(expediente, lista, borrador));
    }

    public ResumenExpediente enviar(Long expedienteId, String docente) {
        Expediente expediente = buscar(expedienteId);
        if (!Objects.equals(expediente.docenteRevisor(), docente)) {
            throw new NoAutorizadoException("Solo el docente revisor asignado puede enviar el memorándum");
        }
        expedientes.actualizar(expediente.enviarAlPresidente(observaciones.listarPorExpediente(expedienteId),
                LocalDate.now(reloj)));
        return expedientes.resumen(expedienteId).orElseThrow();
    }

    private Memorandum memorandum(Expediente expediente, List<Observacion> lista, boolean borrador) {
        ResumenExpediente resumen = expedientes.resumen(expediente.id()).orElseThrow();
        String docente = docentes.buscar(expediente.docenteRevisor()).map(Docente::nombre)
                .orElse(expediente.docenteRevisor());
        LocalDate fecha = borrador ? LocalDate.now(reloj) : expediente.fechaEnvio();
        var numero = new AtomicInteger();
        List<Memorandum.Fila> filas = lista.stream().filter(Observacion::vigente)
                .map(o -> new Memorandum.Fila(numero.incrementAndGet(), o.seccion(), o.texto(), o.estado()))
                .toList();
        return new Memorandum("%03d-%d-CPPP-FIG-UNTELS".formatted(expediente.id(), fecha.getYear()), fecha,
                comision.presidente(), docente, expediente.id(), resumen.estudianteNombre(),
                resumen.codigoEstudiante(), resumen.entidad(), filas,
                borrador ? Expediente.resultadoDe(lista) : expediente.resultado(), borrador);
    }

    private Expediente buscar(Long expedienteId) {
        return expedientes.buscarPorId(expedienteId).orElseThrow(() -> new ExpedienteNoEncontradoException(expedienteId));
    }
}
