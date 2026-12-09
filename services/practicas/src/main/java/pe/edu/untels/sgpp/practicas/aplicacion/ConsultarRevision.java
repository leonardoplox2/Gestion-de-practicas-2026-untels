package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ObservacionRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** Lo que ve el docente revisor: su bandeja, el expediente, el informe y el borrador de la IA. */
@Service
@Transactional(readOnly = true)
public class ConsultarRevision {

    private final ExpedienteRepositorio expedientes;
    private final ObservacionRepositorio observaciones;

    public ConsultarRevision(ExpedienteRepositorio expedientes, ObservacionRepositorio observaciones) {
        this.expedientes = expedientes;
        this.observaciones = observaciones;
    }

    public List<ResumenExpediente> bandejaDelDocente(String docenteUsuario) {
        return expedientes.listarPorRevisor(docenteUsuario, EstadoExpediente.EN_REVISION);
    }

    public ResumenExpediente expediente(Long expedienteId) {
        return expedientes.resumen(expedienteId).orElseThrow(() -> new ExpedienteNoEncontradoException(expedienteId));
    }

    public List<Observacion> borrador(Long expedienteId) {
        return observaciones.listarPorExpediente(expedienteId);
    }

    public ArchivoPdf informe(Long expedienteId) {
        expediente(expedienteId);
        return expedientes.archivos(expedienteId).informe();
    }
}
