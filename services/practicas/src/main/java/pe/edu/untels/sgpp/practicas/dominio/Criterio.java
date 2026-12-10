package pe.edu.untels.sgpp.practicas.dominio;

/** Criterio del banco de observaciones (CU-44): qué se revisa en cada sección del informe F-06. */
public record Criterio(String codigo, String seccion, String criterio, String observacionTipo) {
}
