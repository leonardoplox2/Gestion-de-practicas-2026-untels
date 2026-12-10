package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** CU-33: consultas de expedientes para el estudiante y las bandejas. */
@Service
@Transactional(readOnly = true)
public class ConsultarExpedientes {

    private final PracticaRepositorio practicas;
    private final ExpedienteRepositorio expedientes;

    public ConsultarExpedientes(PracticaRepositorio practicas, ExpedienteRepositorio expedientes) {
        this.practicas = practicas;
        this.expedientes = expedientes;
    }

    public Optional<Expediente> delEstudiante(String estudianteUsuario) {
        return practicas.buscarPorEstudiante(estudianteUsuario)
                .flatMap(p -> expedientes.buscarUltimoPorPractica(p.id()));
    }

    public List<ResumenExpediente> porEstado(EstadoExpediente estado) {
        return expedientes.listarPorEstado(estado);
    }
}
