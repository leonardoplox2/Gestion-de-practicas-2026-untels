package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

public interface CriterioRepositorio {

    /** Criterios vigentes en el orden del informe. */
    List<Criterio> listarVigentes();
}
