package pe.edu.untels.sgpp.practicas.aplicacion;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;

/** CU-40: el Presidente de la Comisión asigna un docente revisor al expediente. */
@Service
public class AsignarRevisor {

    private final ExpedienteRepositorio expedientes;
    private final DocenteRepositorio docentes;
    private final ApplicationEventPublisher eventos;

    public AsignarRevisor(ExpedienteRepositorio expedientes, DocenteRepositorio docentes,
            ApplicationEventPublisher eventos) {
        this.expedientes = expedientes;
        this.docentes = docentes;
        this.eventos = eventos;
    }

    @Transactional
    public Expediente ejecutar(Long expedienteId, String docenteUsuario) {
        if (!docentes.existe(docenteUsuario)) {
            throw new ReglaNegocioException("El docente " + docenteUsuario + " no está registrado");
        }
        Expediente expediente = expedientes.buscarPorId(expedienteId)
                .orElseThrow(() -> new ExpedienteNoEncontradoException(expedienteId));
        Expediente asignado = expedientes.actualizar(expediente.asignarRevisor(docenteUsuario));
        eventos.publishEvent(new RevisorAsignado(asignado.id()));
        return asignado;
    }
}
