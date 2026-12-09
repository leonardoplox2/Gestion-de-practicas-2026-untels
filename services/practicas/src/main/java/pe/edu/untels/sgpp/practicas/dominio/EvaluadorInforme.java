package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

/** Puerto del módulo de IA (ADR 0002). Lo implementan los adaptadores Gemini y simulado. */
public interface EvaluadorInforme {

    Evaluacion evaluar(ArchivoPdf informe, ArchivoPdf declaracionJurada, List<Criterio> criterios);
}
