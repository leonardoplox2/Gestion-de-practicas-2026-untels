package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;

interface PracticaJpaRepository extends JpaRepository<PracticaEntidad, Long> {

    Optional<PracticaEntidad> findByEstudianteUsuario(String estudianteUsuario);

    List<PracticaEntidad> findByEstadoInOrderById(Collection<EstadoPractica> estados);
}
