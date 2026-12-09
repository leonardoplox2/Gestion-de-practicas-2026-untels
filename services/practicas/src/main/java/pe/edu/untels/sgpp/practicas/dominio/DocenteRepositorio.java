package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

public interface DocenteRepositorio {

    List<Docente> listar();

    boolean existe(String usuario);
}
