package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface ExpedienteRepositorio {

    Expediente guardar(Expediente expediente, ArchivoPdf informe, ArchivoPdf declaracionJurada);

    Optional<Expediente> buscarPorId(Long id);

    ArchivosExpediente archivos(Long expedienteId);

    Expediente actualizar(Expediente expediente);

    Optional<Expediente> buscarUltimoPorPractica(Long practicaId);

    List<ResumenExpediente> listarPorEstado(EstadoExpediente estado);

    List<ResumenExpediente> listarPorRevisor(String docenteUsuario, EstadoExpediente estado);

    Optional<ResumenExpediente> resumen(Long expedienteId);
}
