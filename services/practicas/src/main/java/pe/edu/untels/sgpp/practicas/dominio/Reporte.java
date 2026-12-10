package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;
import java.util.List;

/** CU-35: resumen de prácticas de un periodo para la Dirección y la Comisión. */
public record Reporte(LocalDate desde, LocalDate hasta, long practicas, long horas, List<Conteo> porEstado,
        List<PorEntidad> porEntidad, List<Conteo> informes, List<Conteo> solicitudes, List<Conteo> incidencias) {

    public record Conteo(String clave, long cantidad) {
    }

    public record PorEntidad(String entidad, long practicantes, long horas) {
    }
}
