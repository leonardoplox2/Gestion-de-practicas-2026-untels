package pe.edu.untels.sgpp.practicas.dominio;

/** Lo que el evaluador concluye sobre un criterio. */
public record ResultadoCriterio(String codigo, EstadoObservacion estado, String texto) {
}
