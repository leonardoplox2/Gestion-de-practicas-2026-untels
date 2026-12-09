package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.ArchivosExpediente;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** Adaptador JPA del puerto ExpedienteRepositorio. */
@Repository
class ExpedienteRepositorioJpa implements ExpedienteRepositorio {

    private final ExpedienteJpaRepository expedientes;
    private final ArchivoJpaRepository archivos;

    ExpedienteRepositorioJpa(ExpedienteJpaRepository expedientes, ArchivoJpaRepository archivos) {
        this.expedientes = expedientes;
        this.archivos = archivos;
    }

    @Override
    public Expediente guardar(Expediente expediente, ArchivoPdf informe, ArchivoPdf declaracionJurada) {
        ExpedienteEntidad guardado = expedientes.save(ExpedienteEntidad.de(expediente));
        archivos.save(ArchivoEntidad.de(guardado.id, ArchivoEntidad.INFORME, informe.nombre(), informe.contenido()));
        archivos.save(ArchivoEntidad.de(guardado.id, ArchivoEntidad.DECLARACION_JURADA,
                declaracionJurada.nombre(), declaracionJurada.contenido()));
        return guardado.aDominio();
    }

    @Override
    public Optional<Expediente> buscarPorId(Long id) {
        return expedientes.findById(id).map(ExpedienteEntidad::aDominio);
    }

    @Override
    public ArchivosExpediente archivos(Long expedienteId) {
        ArchivoEntidad informe = archivos.findByExpedienteIdAndTipo(expedienteId, ArchivoEntidad.INFORME);
        ArchivoEntidad dj = archivos.findByExpedienteIdAndTipo(expedienteId, ArchivoEntidad.DECLARACION_JURADA);
        return new ArchivosExpediente(new ArchivoPdf(informe.nombre, informe.contenido), new ArchivoPdf(dj.nombre, dj.contenido));
    }

    @Override
    public Expediente actualizar(Expediente expediente) {
        return expedientes.save(ExpedienteEntidad.de(expediente)).aDominio();
    }

    @Override
    public Optional<Expediente> buscarUltimoPorPractica(Long practicaId) {
        return expedientes.findFirstByPracticaIdOrderByIdDesc(practicaId).map(ExpedienteEntidad::aDominio);
    }

    @Override
    public List<ResumenExpediente> listarPorEstado(EstadoExpediente estado) {
        return expedientes.listarPorEstado(estado);
    }

    @Override
    public List<ResumenExpediente> listarPorRevisor(String docenteUsuario, EstadoExpediente estado) {
        return expedientes.listarPorRevisor(docenteUsuario, estado);
    }

    @Override
    public Optional<ResumenExpediente> resumen(Long expedienteId) {
        return expedientes.resumen(expedienteId);
    }
}
