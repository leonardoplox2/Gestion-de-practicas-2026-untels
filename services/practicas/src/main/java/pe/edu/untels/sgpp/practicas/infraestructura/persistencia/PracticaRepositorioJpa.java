package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.Optional;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;

/** Adaptador JPA del puerto PracticaRepositorio. */
@Repository
class PracticaRepositorioJpa implements PracticaRepositorio {

    private final PracticaJpaRepository jpa;

    PracticaRepositorioJpa(PracticaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Practica> buscarPorEstudiante(String estudianteUsuario) {
        return jpa.findByEstudianteUsuario(estudianteUsuario).map(PracticaEntidad::aDominio);
    }
}
