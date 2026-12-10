package pe.edu.untels.sgpp.practicas.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Fila del informe de evaluación (memorándum): una sección, su estado y la observación.
 * Guarda lo que propuso la IA (estadoIa, textoIa) y lo que decidió el docente, que tiene la última palabra.
 */
public record Observacion(
        Long id,
        Long expedienteId,
        int numero,
        String codigoCriterio,
        String seccion,
        EstadoObservacion estado,
        String texto,
        OrigenObservacion origen,
        String generadoPor,
        DecisionDocente decision,
        EstadoObservacion estadoIa,
        String textoIa) {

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
            EstadoObservacion estado = r == null ? EstadoObservacion.OBSERVADO : r.estado();
            String texto = r == null ? NO_EVALUADO : r.texto();
            borrador.add(new Observacion(null, expedienteId, borrador.size() + 1, criterio.codigo(), criterio.seccion(),
                    estado, texto, OrigenObservacion.IA, evaluacion.generadoPor(), DecisionDocente.PENDIENTE, estado, texto));
        }
        return borrador;
    }

    /** CU-42: el docente agrega una observación que la IA no propuso. */
    public static Observacion agregada(Long expedienteId, int numero, String seccion, EstadoObservacion estado, String texto) {
        validar(seccion, "la sección");
        validar(texto, "la observación");
        return new Observacion(null, expedienteId, numero, null, seccion.strip(), estado, texto.strip(),
                OrigenObservacion.DOCENTE, null, DecisionDocente.AGREGADA, null, null);
    }

    public Observacion confirmar() {
        noEliminada();
        return conDecision(estado, texto, origen == OrigenObservacion.DOCENTE ? decision : DecisionDocente.CONFIRMADA);
    }

    public Observacion modificar(EstadoObservacion nuevoEstado, String nuevoTexto) {
        noEliminada();
        validar(nuevoTexto, "la observación");
        return conDecision(nuevoEstado, nuevoTexto.strip(),
                origen == OrigenObservacion.DOCENTE ? DecisionDocente.AGREGADA : DecisionDocente.MODIFICADA);
    }

    /** Se marca como eliminada en lugar de borrarla, para conservar lo que propuso la IA. */
    public Observacion eliminar() {
        return conDecision(estado, texto, DecisionDocente.ELIMINADA);
    }

    public boolean vigente() {
        return decision != DecisionDocente.ELIMINADA;
    }

    private Observacion conDecision(EstadoObservacion nuevoEstado, String nuevoTexto, DecisionDocente nuevaDecision) {
        return new Observacion(id, expedienteId, numero, codigoCriterio, seccion, nuevoEstado, nuevoTexto, origen,
                generadoPor, nuevaDecision, estadoIa, textoIa);
    }

    private void noEliminada() {
        if (!vigente()) {
            throw new ReglaNegocioException("La observación " + numero + " fue eliminada");
        }
    }

    private static void validar(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("Escribe " + campo);
        }
    }
}
