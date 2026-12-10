package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** CU-38: caso que el reglamento no contempla; lo resuelve el Director o el Coordinador (2.ª DCF). */
public record CasoNoContemplado(Long id, Long practicaId, String descripcion, String registradoPor, LocalDate fecha,
        Estado estado, String resolucion, String resueltoPor, LocalDate fechaResolucion) {

    public enum Estado { PENDIENTE, RESUELTO }

    public static CasoNoContemplado registrar(Long practicaId, String descripcion, String usuario, LocalDate hoy) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ReglaNegocioException("Describe el caso no contemplado");
        }
        return new CasoNoContemplado(null, practicaId, descripcion.strip(), usuario, hoy, Estado.PENDIENTE, null, null, null);
    }

    public CasoNoContemplado resolver(String texto, String usuario, LocalDate hoy) {
        if (estado != Estado.PENDIENTE) {
            throw new ReglaNegocioException("El caso ya fue resuelto");
        }
        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException("Escribe la resolución del caso");
        }
        return new CasoNoContemplado(id, practicaId, descripcion, registradoPor, fecha, Estado.RESUELTO, texto.strip(), usuario, hoy);
    }
}
