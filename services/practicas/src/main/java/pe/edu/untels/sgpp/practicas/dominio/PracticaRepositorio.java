package pe.edu.untels.sgpp.practicas.dominio;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Puerto de persistencia; lo implementa la capa de infraestructura. */
public interface PracticaRepositorio {

    Optional<Practica> buscarPorEstudiante(String estudianteUsuario);

    Optional<Practica> buscarPorId(Long id);

    List<Practica> listarPorEstados(Collection<EstadoPractica> estados);

    List<Practica> listar();

    Practica guardar(Practica practica);
}
