package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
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

    @Override
    public Optional<Practica> buscarPorId(Long id) {
        return jpa.findById(id).map(PracticaEntidad::aDominio);
    }

    @Override
    public List<Practica> listarPorEstados(Collection<EstadoPractica> estados) {
        return jpa.findByEstadoInOrderById(estados).stream().map(PracticaEntidad::aDominio).toList();
    }

    @Override
    public List<Practica> listar() {
        return jpa.findAll(Sort.by("id")).stream().map(PracticaEntidad::aDominio).toList();
    }

    @Override
    public Practica guardar(Practica practica) {
        return jpa.save(PracticaEntidad.de(practica)).aDominio();
    }
}
