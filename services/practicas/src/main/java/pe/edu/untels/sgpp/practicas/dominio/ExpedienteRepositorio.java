package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface ExpedienteRepositorio {

    Expediente guardar(Expediente expediente, ArchivoPdf informe, ArchivoPdf declaracionJurada);

    Optional<Expediente> buscarPorId(Long id);

    Expediente actualizar(Expediente expediente);

    Optional<Expediente> buscarUltimoPorPractica(Long practicaId);

    List<ResumenExpediente> listarPorEstado(EstadoExpediente estado);
}
