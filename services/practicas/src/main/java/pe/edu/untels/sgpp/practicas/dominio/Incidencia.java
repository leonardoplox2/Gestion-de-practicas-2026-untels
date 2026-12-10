package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** CU-20 y CU-21: incidencia o abandono (Art. 24, 26) y su resolución por el Director. */
public record Incidencia(Long id, Long practicaId, Tipo tipo, String descripcion, String reportadoPor, LocalDate fecha,
        Estado estado, String resolucion) {

    public enum Tipo { INCIDENCIA, ABANDONO }

    public enum Estado { ABIERTA, SANCIONADA, ARCHIVADA }

    public static Incidencia reportar(Long practicaId, Tipo tipo, String descripcion, String usuario, LocalDate hoy) {
        if (tipo == null || descripcion == null || descripcion.isBlank()) {
            throw new ReglaNegocioException("Indica el tipo y describe la incidencia");
        }
        return new Incidencia(null, practicaId, tipo, descripcion.strip(), usuario, hoy, Estado.ABIERTA, null);
    }

    /** CU-21: sancionar (anula la práctica) o archivar, siempre con la resolución escrita. */
    public Incidencia resolver(boolean sancionar, String texto) {
        if (estado != Estado.ABIERTA) {
            throw new ReglaNegocioException("La incidencia ya fue resuelta");
        }
        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException("Escribe la resolución");
        }
        return new Incidencia(id, practicaId, tipo, descripcion, reportadoPor, fecha,
                sancionar ? Estado.SANCIONADA : Estado.ARCHIVADA, texto.strip());
    }
}
