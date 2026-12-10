package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface DocenteRepositorio {

    List<Docente> listar();

    boolean existe(String usuario);

    Optional<Docente> buscar(String usuario);
}
