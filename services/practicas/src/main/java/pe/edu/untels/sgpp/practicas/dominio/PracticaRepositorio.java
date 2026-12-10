package pe.edu.untels.sgpp.practicas.dominio;

import java.util.Optional;

/** Puerto de persistencia; lo implementa la capa de infraestructura. */
public interface PracticaRepositorio {

    Optional<Practica> buscarPorEstudiante(String estudianteUsuario);
}
