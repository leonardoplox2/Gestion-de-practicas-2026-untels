package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

/** Persistencia de ampliaciones, dictámenes y constancias (CU-25, CU-28 a CU-30). */
public interface CierreRepositorio {

    Optional<Ampliacion> ampliacion(Long practicaId);

    List<Ampliacion> ampliaciones();

    void guardar(Ampliacion ampliacion);

    Optional<Cierre> cierre(Long practicaId);

    List<Cierre> cierres();

    void guardar(Cierre cierre);
}
