package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface CasoRepositorio {

    CasoNoContemplado guardar(CasoNoContemplado caso);

    Optional<CasoNoContemplado> buscar(Long id);

    List<CasoNoContemplado> listar();
}
