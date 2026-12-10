package pe.edu.untels.sgpp.documentos.dominio;

import java.time.LocalDate;
import java.util.List;

/**
 * Datos del memorándum del informe de evaluación (CU-13), según
 * docs/requisitos/plantilla-informe-evaluacion.md. Lo arma el servicio practicas.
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
        String resultado,
        boolean borrador) {

    public record Fila(int numero, String seccion, String observacion, String estado) {
    }

    public Memorandum {
        if (filas == null || filas.isEmpty()) {
            throw new IllegalArgumentException("El memorándum necesita al menos una observación");
        }
    }
}
