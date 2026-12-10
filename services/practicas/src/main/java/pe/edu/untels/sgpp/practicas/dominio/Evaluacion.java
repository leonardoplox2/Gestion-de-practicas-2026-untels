package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

/** Respuesta del evaluador: qué lo generó (modelo o "simulado") y el resultado por criterio. */
public record Evaluacion(String generadoPor, List<ResultadoCriterio> resultados) {
}
