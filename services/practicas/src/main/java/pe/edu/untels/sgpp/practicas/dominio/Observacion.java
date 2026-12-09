package pe.edu.untels.sgpp.practicas.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Fila del informe de evaluación (memorándum): una sección, su estado y la observación. */
public record Observacion(
        Long id,
        Long expedienteId,
        int numero,
        String codigoCriterio,
        String seccion,
        EstadoObservacion estado,
        String texto,
        OrigenObservacion origen,
        String generadoPor) {

    static final String NO_EVALUADO = "La IA no evaluó este criterio; revísalo manualmente.";

    /**
     * CU-41: arma el borrador con una fila por criterio vigente, en el orden del banco.
     * Se ignora lo que la IA devuelva fuera del banco y lo que omita queda OBSERVADO para el docente.
     */
    public static List<Observacion> borradorDeIa(Long expedienteId, List<Criterio> criterios, Evaluacion evaluacion) {
        Map<String, ResultadoCriterio> porCodigo = evaluacion.resultados().stream()
                .collect(Collectors.toMap(ResultadoCriterio::codigo, Function.identity(), (a, b) -> a));
        var borrador = new ArrayList<Observacion>();
        for (Criterio criterio : criterios) {
            ResultadoCriterio r = porCodigo.get(criterio.codigo());
            borrador.add(new Observacion(null, expedienteId, borrador.size() + 1, criterio.codigo(), criterio.seccion(),
                    r == null ? EstadoObservacion.OBSERVADO : r.estado(),
                    r == null ? NO_EVALUADO : r.texto(),
                    OrigenObservacion.IA, evaluacion.generadoPor()));
        }
        return borrador;
    }
}
