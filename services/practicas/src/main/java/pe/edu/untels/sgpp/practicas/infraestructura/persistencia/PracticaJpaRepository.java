package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface PracticaJpaRepository extends JpaRepository<PracticaEntidad, Long> {

    Optional<PracticaEntidad> findByEstudianteUsuario(String estudianteUsuario);
}
