package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;
import java.util.List;

/**
 * Memorándum del informe de evaluación (CU-13), según docs/requisitos/plantilla-informe-evaluacion.md.
 * {@code borrador} marca la vista previa que el docente ve antes de enviarlo.
 */
public record Memorandum(
        String numero,
        LocalDate fecha,
        String presidente,
        String docente,
        Long expediente,
        String estudiante,
        String codigoEstudiante,
        String entidad,
        List<Fila> filas,
        EstadoObservacion resultado,
        boolean borrador) {

    public record Fila(int numero, String seccion, String observacion, EstadoObservacion estado) {
    }
}
