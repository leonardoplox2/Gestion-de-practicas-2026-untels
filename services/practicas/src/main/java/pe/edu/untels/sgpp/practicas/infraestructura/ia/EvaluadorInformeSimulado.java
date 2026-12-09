package pe.edu.untels.sgpp.practicas.infraestructura.ia;

import java.util.List;
import java.util.Set;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Criterio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.Evaluacion;
import pe.edu.untels.sgpp.practicas.dominio.EvaluadorInforme;
import pe.edu.untels.sgpp.practicas.dominio.ResultadoCriterio;

/**
 * Evaluador sin IA para pruebas y para trabajar sin clave (ADR 0002): resultado fijo y predecible,
 * con dos secciones observadas para que la demo muestre ambos estados.
 */
public class EvaluadorInformeSimulado implements EvaluadorInforme {

    static final String NOMBRE = "simulado";
    private static final Set<String> OBSERVADOS = Set.of("OBS-09", "OBS-11");

    private final String generadoPor;

    public EvaluadorInformeSimulado() {
        this(NOMBRE);
    }

    EvaluadorInformeSimulado(String generadoPor) {
        this.generadoPor = generadoPor;
    }

    @Override
    public Evaluacion evaluar(ArchivoPdf informe, ArchivoPdf declaracionJurada, List<Criterio> criterios) {
        return new Evaluacion(generadoPor, criterios.stream()
                .map(c -> OBSERVADOS.contains(c.codigo())
                        ? new ResultadoCriterio(c.codigo(), EstadoObservacion.OBSERVADO, c.observacionTipo())
                        : new ResultadoCriterio(c.codigo(), EstadoObservacion.CONFORME, "Cumple: " + c.criterio()))
                .toList());
    }
}
