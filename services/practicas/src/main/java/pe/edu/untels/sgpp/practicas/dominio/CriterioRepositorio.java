package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface CriterioRepositorio {

    /** Criterios vigentes en el orden del informe. */
    List<Criterio> listarVigentes();

    /** CU-44: todo el banco, vigentes y retirados. */
    List<CriterioBanco> listarBanco();

    Optional<CriterioBanco> buscar(String codigo);

    void guardar(CriterioBanco criterio);
}
