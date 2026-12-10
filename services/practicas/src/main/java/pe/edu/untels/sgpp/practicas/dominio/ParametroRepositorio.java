package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

public interface ParametroRepositorio {

    List<Parametro> listar();

    void actualizar(String clave, int valor);
}
