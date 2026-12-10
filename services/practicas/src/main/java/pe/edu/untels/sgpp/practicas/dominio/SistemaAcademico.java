package pe.edu.untels.sgpp.practicas.dominio;

import java.util.Optional;

/** Puerto hacia el sistema académico (CU-03). En la demo lo simula una tabla local. */
public interface SistemaAcademico {

    Optional<DatosAcademicos> buscar(String usuario);
}
