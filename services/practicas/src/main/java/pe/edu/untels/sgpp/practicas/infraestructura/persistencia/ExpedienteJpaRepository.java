package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

interface ExpedienteJpaRepository extends JpaRepository<ExpedienteEntidad, Long> {

    Optional<ExpedienteEntidad> findFirstByPracticaIdOrderByIdDesc(Long practicaId);

    @Query("""
            select new pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente(
                e.id, p.estudianteNombre, p.codigoEstudiante, p.entidad,
                e.fechaPresentacion, e.fueraDePlazo, e.estado, e.docenteRevisor,
                (select d.nombre from DocenteEntidad d where d.usuario = e.docenteRevisor),
                e.resultado, e.comentarioDevolucion, e.expedienteAnteriorId)
            from ExpedienteEntidad e, PracticaEntidad p
            where p.id = e.practicaId and e.estado = :estado
            order by e.fechaPresentacion, e.id
            """)
    List<ResumenExpediente> listarPorEstado(EstadoExpediente estado);

    @Query("""
            select new pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente(
                e.id, p.estudianteNombre, p.codigoEstudiante, p.entidad,
                e.fechaPresentacion, e.fueraDePlazo, e.estado, e.docenteRevisor,
                (select d.nombre from DocenteEntidad d where d.usuario = e.docenteRevisor),
                e.resultado, e.comentarioDevolucion, e.expedienteAnteriorId)
            from ExpedienteEntidad e, PracticaEntidad p
            where p.id = e.practicaId and e.docenteRevisor = :docenteUsuario and e.estado = :estado
            order by e.fechaPresentacion, e.id
            """)
    List<ResumenExpediente> listarPorRevisor(String docenteUsuario, EstadoExpediente estado);

    @Query("""
            select new pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente(
                e.id, p.estudianteNombre, p.codigoEstudiante, p.entidad,
                e.fechaPresentacion, e.fueraDePlazo, e.estado, e.docenteRevisor,
                (select d.nombre from DocenteEntidad d where d.usuario = e.docenteRevisor),
                e.resultado, e.comentarioDevolucion, e.expedienteAnteriorId)
            from ExpedienteEntidad e, PracticaEntidad p
            where p.id = e.practicaId and e.id = :expedienteId
            """)
    Optional<ResumenExpediente> resumen(Long expedienteId);
}
