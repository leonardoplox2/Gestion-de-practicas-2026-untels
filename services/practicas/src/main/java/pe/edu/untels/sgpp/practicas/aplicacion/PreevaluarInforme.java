package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import pe.edu.untels.sgpp.practicas.dominio.ArchivosExpediente;
import pe.edu.untels.sgpp.practicas.dominio.Criterio;
import pe.edu.untels.sgpp.practicas.dominio.CriterioRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Evaluacion;
import pe.edu.untels.sgpp.practicas.dominio.EvaluadorInforme;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ObservacionRepositorio;

/**
 * CU-41: al asignarse el revisor, la IA revisa el informe contra el banco de observaciones y deja
 * un borrador. Corre en segundo plano, después de confirmar la asignación, para no hacer esperar al Presidente.
 */
@Service
public class PreevaluarInforme {

    private static final Logger log = LoggerFactory.getLogger(PreevaluarInforme.class);

    private final ExpedienteRepositorio expedientes;
    private final CriterioRepositorio criterios;
    private final ObservacionRepositorio observaciones;
    private final EvaluadorInforme evaluador;

    public PreevaluarInforme(ExpedienteRepositorio expedientes, CriterioRepositorio criterios,
            ObservacionRepositorio observaciones, EvaluadorInforme evaluador) {
        this.expedientes = expedientes;
        this.criterios = criterios;
        this.observaciones = observaciones;
        this.evaluador = evaluador;
    }

    @Async
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alAsignarRevisor(RevisorAsignado evento) {
        ejecutar(evento.expedienteId());
    }

    @Transactional
    public void ejecutar(Long expedienteId) {
        if (!observaciones.listarPorExpediente(expedienteId).isEmpty()) {
            return;
        }
        List<Criterio> vigentes = criterios.listarVigentes();
        ArchivosExpediente archivos = expedientes.archivos(expedienteId);
        Evaluacion evaluacion = evaluador.evaluar(archivos.informe(), archivos.declaracionJurada(), vigentes);
        observaciones.guardarTodas(Observacion.borradorDeIa(expedienteId, vigentes, evaluacion));
        log.info("Borrador de IA del expediente {} generado por {}", expedienteId, evaluacion.generadoPor());
    }
}
